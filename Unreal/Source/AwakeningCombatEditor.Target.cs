using UnrealBuildTool;
using System.Collections.Generic;

public class AwakeningCombatEditorTarget : TargetRules
{
    public AwakeningCombatEditorTarget(TargetInfo Target) : base(Target)
    {
        Type = TargetType.Editor;
        DefaultBuildSettings = BuildSettingsVersion.V5;
        ExtraModuleNames.Add("AwakeningCombat");
    }
}
