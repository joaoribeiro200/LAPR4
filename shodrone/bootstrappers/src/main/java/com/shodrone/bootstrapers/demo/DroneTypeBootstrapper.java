package com.shodrone.bootstrapers.demo;

import com.shodrone.dronemanagement.application.RegisterDroneTypeController;
import eapli.framework.actions.Action;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DroneTypeBootstrapper implements Action {

    private static final Logger LOGGER = LoggerFactory.getLogger(DroneTypeBootstrapper.class);
    private final RegisterDroneTypeController controller = new RegisterDroneTypeController();

    @Override
    public boolean execute() {
        try {
            registerDroneType("Quadricóptero", "Drone com quatro rotores, ideal para formações básicas e padrões simples no céu. Equipado com LEDs RGB de alto brilho.");
            registerDroneType("Hexacóptero", "Drone com seis rotores que oferece maior estabilidade em ventos, perfeito para posicionamento preciso em coreografias complexas no céu.");
            registerDroneType("Octocóptero", "Drone com oito rotores, proporciona máxima estabilidade para manter posições fixas em formações de imagens detalhadas no céu noturno.");
            registerDroneType("Micro-Swarm", "Drone leve e compacto projetado para enxames de alta densidade, criando imagens com resolução superior através de formações massivas.");
            registerDroneType("Pixel Master", "Drone especializado com painéis LED programáveis de alta intensidade, ideal para criar pontos luminosos definidos em shows noturnos.");
            registerDroneType("Formation Pro", "Drone com sistema de posicionamento avançado para sincronização perfeita em formações coordenadas e transições fluidas entre imagens.");

            LOGGER.info("Tipos de drone padrão registrados com sucesso.");
            return true;
        } catch (Exception e) {
            LOGGER.error("Erro ao registrar tipos de drone padrão", e);
            return false;
        }
    }

    private void registerDroneType(final String name, final String description) {
        controller.registerDroneType(name, description);
        LOGGER.debug("Tipo de drone '{}' registrado.", name);
    }
}