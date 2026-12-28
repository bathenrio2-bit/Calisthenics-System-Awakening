#include "AwakeningEncounterSubsystem.h"

#include "Dom/JsonObject.h"
#include "Serialization/JsonReader.h"
#include "Serialization/JsonSerializer.h"

namespace
{
    constexpr int32 AwakeningProtocolVersion = 1;
    constexpr int32 MaxBridgeMessageLength = 64 * 1024;

    bool HasNonEmptyString(const TSharedPtr<FJsonObject>& Object, const TCHAR* Field, FString& OutValue)
    {
        if (!Object.IsValid() || !Object->HasTypedField<EJson::String>(Field))
        {
            return false;
        }

        OutValue = Object->GetStringField(Field);
        return !OutValue.TrimStartAndEnd().IsEmpty();
    }

    bool IsAllowedClass(const FString& ClassId)
    {
        const FString Normalized = ClassId.TrimStartAndEnd().ToLower();
        return Normalized == TEXT("mage")
            || Normalized == TEXT("guerrier")
            || Normalized == TEXT("warrior")
            || Normalized == TEXT("chevalier de la mort")
            || Normalized == TEXT("death_knight")
            || Normalized == TEXT("deathknight")
            || Normalized == TEXT("voleur")
            || Normalized == TEXT("thief");
    }
}

bool UAwakeningEncounterSubsystem::ParseEnvelope(
    const FString& JsonMessage,
    FString& OutMessageId,
    FString& OutType,
    TSharedPtr<FJsonObject>& OutPayload,
    FString& OutError) const
{
    if (JsonMessage.IsEmpty() || JsonMessage.Len() > MaxBridgeMessageLength)
    {
        OutError = TEXT("Message vide ou trop volumineux.");
        return false;
    }

    TSharedPtr<FJsonObject> Root;
    const TSharedRef<TJsonReader<>> Reader = TJsonReaderFactory<>::Create(JsonMessage);
    if (!FJsonSerializer::Deserialize(Reader, Root) || !Root.IsValid())
    {
        OutError = TEXT("JSON invalide.");
        return false;
    }

    double ProtocolVersion = 0.0;
    if (!Root->TryGetNumberField(TEXT("protocolVersion"), ProtocolVersion)
        || FMath::FloorToDouble(ProtocolVersion) != ProtocolVersion
        || static_cast<int32>(ProtocolVersion) != AwakeningProtocolVersion)
    {
        OutError = TEXT("Version du protocole non prise en charge.");
        return false;
    }

    if (!HasNonEmptyString(Root, TEXT("messageId"), OutMessageId)
        || !HasNonEmptyString(Root, TEXT("type"), OutType)
        || !Root->HasTypedField<EJson::Object>(TEXT("payload")))
    {
        OutError = TEXT("Enveloppe incomplète.");
        return false;
    }

    OutPayload = Root->GetObjectField(TEXT("payload"));
    if (!OutPayload.IsValid())
    {
        OutError = TEXT("Payload invalide.");
        return false;
    }

    return true;
}

bool UAwakeningEncounterSubsystem::AcceptStartEncounterJson(
    const FString& JsonMessage,
    FString& OutError)
{
    FString MessageId;
    FString Type;
    TSharedPtr<FJsonObject> Payload;
    if (!ParseEnvelope(JsonMessage, MessageId, Type, Payload, OutError))
    {
        return false;
    }

    if (Type != TEXT("StartEncounter"))
    {
        OutError = TEXT("Type de message inattendu.");
        return false;
    }

    if (SeenMessageIds.Contains(MessageId))
    {
        OutError = TEXT("Message déjà traité.");
        return false;
    }

    if (bHasActiveEncounter)
    {
        OutError = TEXT("Un affrontement est déjà actif.");
        return false;
    }

    FString EncounterId;
    if (!HasNonEmptyString(Payload, TEXT("encounterId"), EncounterId)
        || !Payload->HasTypedField<EJson::Object>(TEXT("player"))
        || !Payload->HasTypedField<EJson::Object>(TEXT("tower"))
        || !Payload->HasTypedField<EJson::Object>(TEXT("boss")))
    {
        OutError = TEXT("Données d'affrontement incomplètes.");
        return false;
    }

    const TSharedPtr<FJsonObject> Player = Payload->GetObjectField(TEXT("player"));
    const TSharedPtr<FJsonObject> Tower = Payload->GetObjectField(TEXT("tower"));
    const TSharedPtr<FJsonObject> Boss = Payload->GetObjectField(TEXT("boss"));

    FAwakeningEncounterSummary Candidate;
    Candidate.EncounterId = EncounterId;

    if (!HasNonEmptyString(Player, TEXT("classId"), Candidate.PlayerClassId)
        || !IsAllowedClass(Candidate.PlayerClassId)
        || !HasNonEmptyString(Tower, TEXT("towerId"), Candidate.TowerId)
        || !HasNonEmptyString(Boss, TEXT("deityId"), Candidate.DeityId))
    {
        OutError = TEXT("Identifiants de classe, tour ou boss invalides.");
        return false;
    }

    double Floor = 0.0;
    double Level = 0.0;
    if (!Tower->TryGetNumberField(TEXT("floor"), Floor)
        || !Player->TryGetNumberField(TEXT("level"), Level)
        || Floor < 1.0 || Level < 1.0
        || Floor > 10000.0 || Level > 100000.0
        || FMath::FloorToDouble(Floor) != Floor
        || FMath::FloorToDouble(Level) != Level)
    {
        OutError = TEXT("Étage ou niveau invalide.");
        return false;
    }

    Candidate.TowerFloor = static_cast<int32>(Floor);
    Candidate.PlayerLevel = static_cast<int32>(Level);

    ActiveEncounter = Candidate;
    bHasActiveEncounter = true;
    bTerminalMessageAccepted = false;
    SeenMessageIds.Add(MessageId);
    OutError.Reset();
    return true;
}

bool UAwakeningEncounterSubsystem::AcceptEncounterFinishedJson(
    const FString& JsonMessage,
    FString& OutError)
{
    FString MessageId;
    FString Type;
    TSharedPtr<FJsonObject> Payload;
    if (!ParseEnvelope(JsonMessage, MessageId, Type, Payload, OutError))
    {
        return false;
    }

    if (Type != TEXT("EncounterFinished"))
    {
        OutError = TEXT("Type de message inattendu.");
        return false;
    }

    if (SeenMessageIds.Contains(MessageId) || bTerminalMessageAccepted)
    {
        OutError = TEXT("Résultat terminal déjà traité.");
        return false;
    }

    FString EncounterId;
    FString Outcome;
    FString BossId;
    if (!HasNonEmptyString(Payload, TEXT("encounterId"), EncounterId)
        || !HasNonEmptyString(Payload, TEXT("outcome"), Outcome)
        || !HasNonEmptyString(Payload, TEXT("bossId"), BossId))
    {
        OutError = TEXT("Résultat incomplet.");
        return false;
    }

    if (!bHasActiveEncounter || EncounterId != ActiveEncounter.EncounterId
        || BossId != ActiveEncounter.DeityId)
    {
        OutError = TEXT("Le résultat ne correspond pas à l'affrontement actif.");
        return false;
    }

    if (Outcome != TEXT("victory") && Outcome != TEXT("defeat") && Outcome != TEXT("abandoned"))
    {
        OutError = TEXT("Issue d'affrontement inconnue.");
        return false;
    }

    SeenMessageIds.Add(MessageId);
    bTerminalMessageAccepted = true;
    bHasActiveEncounter = false;
    ActiveEncounter = FAwakeningEncounterSummary();
    OutError.Reset();
    return true;
}

void UAwakeningEncounterSubsystem::AbandonActiveEncounter()
{
    bHasActiveEncounter = false;
    bTerminalMessageAccepted = true;
    ActiveEncounter = FAwakeningEncounterSummary();
}
