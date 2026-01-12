package com.shodrone.presentation.figures;

import eapli.framework.actions.Action;

public class ActivateDeactivateFigureCategoryAction implements Action {
    @Override
    public boolean execute(){return new ActivateDeactivateFigureCategoryUI().show();}

}
