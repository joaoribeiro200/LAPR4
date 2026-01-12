package com.shodrone.presentation.figures;

import eapli.framework.actions.Action;

public class EditFigureCategoryAction implements Action{
    @Override
    public boolean execute(){return new EditFigureCategoryUI().show();}
}
