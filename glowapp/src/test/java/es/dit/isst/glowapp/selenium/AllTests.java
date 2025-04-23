package es.dit.isst.glowapp.selenium;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

@RunWith(Suite.class)
@Suite.SuiteClasses({
    LoginTest.class,
    // ReservaClienteTest.class,
    AdminTest.class,
    EditarNegocioTest.class,
    CitasNegocioTest.class,
    NegociosClienteTest.class
})
public class AllTests {
    // No es necesario código adicional.
}

