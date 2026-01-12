package com.shodrone.presentation.figures;

import eapli.framework.actions.Action;

public class ListFigureCategoriesAction implements Action {
    @Override
    public boolean execute(){return new ListFigureCategoriesUI().show();}
}
