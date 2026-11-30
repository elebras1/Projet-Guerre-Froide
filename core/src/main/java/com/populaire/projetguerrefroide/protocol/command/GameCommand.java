package com.populaire.projetguerrefroide.protocol.command;

public sealed interface GameCommand permits ChoosePlayerCountryCommand, BuildBuildingCommand, ExpandBuildingCommand, SuspendBuildingCommand, ResumeBuildingCommand, DemolishBuildingCommand, EnactLawCommand,
    ChooseEventOptionCommand, TakeDecisionCommand, SetEventPreferenceCommand, DiplomaticActionCommand, DeclareWarCommand, OfferPeaceCommand, AnswerPeaceCommand, AnswerAllyCallCommand {
}
