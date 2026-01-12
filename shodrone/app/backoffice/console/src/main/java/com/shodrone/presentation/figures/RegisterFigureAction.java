package com.shodrone.presentation.figures;

import eapli.framework.actions.Action;

public class RegisterFigureAction implements Action {
    @Override
    public boolean execute(){return new RegisterFigureUI().show();}
}
