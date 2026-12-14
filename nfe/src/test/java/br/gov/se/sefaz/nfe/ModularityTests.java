package br.gov.se.sefaz.nfe;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

class ModularityTests {

    @Test 
    void verificarArquiteturaModular() {
        ApplicationModules modules = ApplicationModules.of(NfeApplication.class);

        modules.forEach(System.out::println);
        modules.verify();

        new Documenter(modules)
        .writeModulesAsPlantUml()
        .writeIndividualModulesAsPlantUml();
    }
}
