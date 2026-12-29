package com.populaire.projetguerrefroide.protocol.command;

public sealed interface GameCommand permits ChoosePlayerCountryCommand, BuildBuildingCommand, ExpandBuildingCommand, SuspendBuildingCommand, ResumeBuildingCommand, DemolishBuildingCommand, EnactLawCommand,
    ChooseEventOptionCommand, TakeDecisionCommand, SetEventPreferenceCommand, SetPlanModernizationCommand, DiplomaticActionCommand, DeclareWarCommand, AssignFormationsCommand, OrderUnitCommand, CancelUnitOrderCommand, DisbandFormationCommand, OfferPeaceCommand,
    AnswerPeaceCommand, AnswerAllyCallCommand {
}
