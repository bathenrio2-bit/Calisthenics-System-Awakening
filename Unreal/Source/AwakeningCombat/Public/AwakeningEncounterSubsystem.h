#pragma once

#include "CoreMinimal.h"
#include "Subsystems/GameInstanceSubsystem.h"
#include "AwakeningEncounterSubsystem.generated.h"

USTRUCT(BlueprintType)
struct FAwakeningEncounterSummary
{
    GENERATED_BODY()

    UPROPERTY(BlueprintReadOnly, Category="Awakening|Encounter")
    FString EncounterId;

    UPROPERTY(BlueprintReadOnly, Category="Awakening|Encounter")
    FString TowerId;

    UPROPERTY(BlueprintReadOnly, Category="Awakening|Encounter")
    FString DeityId;

    UPROPERTY(BlueprintReadOnly, Category="Awakening|Encounter")
    FString PlayerClassId;

    UPROPERTY(BlueprintReadOnly, Category="Awakening|Encounter")
    int32 TowerFloor = 0;

    UPROPERTY(BlueprintReadOnly, Category="Awakening|Encounter")
    int32 PlayerLevel = 0;
};

UCLASS()
class AWAKENINGCOMBAT_API UAwakeningEncounterSubsystem : public UGameInstanceSubsystem
{
    GENERATED_BODY()

public:
    UFUNCTION(BlueprintCallable, Category="Awakening|Bridge")
    bool AcceptStartEncounterJson(const FString& JsonMessage, FString& OutError);

    UFUNCTION(BlueprintCallable, Category="Awakening|Bridge")
    bool AcceptEncounterFinishedJson(const FString& JsonMessage, FString& OutError);

    UFUNCTION(BlueprintPure, Category="Awakening|Encounter")
    bool HasActiveEncounter() const { return bHasActiveEncounter; }

    UFUNCTION(BlueprintPure, Category="Awakening|Encounter")
    FAwakeningEncounterSummary GetActiveEncounter() const { return ActiveEncounter; }

    UFUNCTION(BlueprintCallable, Category="Awakening|Bridge")
    void AbandonActiveEncounter();

private:
    bool ParseEnvelope(
        const FString& JsonMessage,
        FString& OutMessageId,
        FString& OutType,
        TSharedPtr<FJsonObject>& OutPayload,
        FString& OutError) const;

    bool bHasActiveEncounter = false;
    bool bTerminalMessageAccepted = false;
    FAwakeningEncounterSummary ActiveEncounter;
    TSet<FString> SeenMessageIds;
};
