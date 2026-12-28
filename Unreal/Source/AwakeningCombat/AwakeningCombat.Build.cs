using UnrealBuildTool;

public class AwakeningCombat : ModuleRules
{
    public AwakeningCombat(ReadOnlyTargetRules Target) : base(Target)
    {
        PCHUsage = PCHUsageMode.UseExplicitOrSharedPCHs;

        PublicDependencyModuleNames.AddRange(new string[]
        {
            "Core",
            "CoreUObject",
            "Engine",
            "InputCore",
            "EnhancedInput",
            "Json"
        });

        PrivateDependencyModuleNames.AddRange(new string[] { });
    }
}
