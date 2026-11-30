package com.populaire.projetguerrefroide.ui.view.diplomacy;

import com.populaire.projetguerrefroide.protocol.command.DiplomaticAction;

public interface DiplomacyPanelListener {
    void onCloseDiplomacyPanelClicked();
    void onDiplomacyCountrySelected(int countryIndex);
    void onDiplomaticActionClicked(DiplomaticAction action);
    void onWarActionClicked(int warAction);
}
