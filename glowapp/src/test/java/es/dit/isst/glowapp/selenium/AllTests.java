package es.dit.isst.glowapp.selenium;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

@RunWith(Suite.class)
@Suite.SuiteClasses({
    LoginTest.class,
    AdminTest.class,
    NegocioTest.class,
    ClienteTest.class
})
public class AllTests {
    // No es necesario código adicional.
}

// public void setUp() {
//     System.setProperty("webdriver.chrome.driver", "C:\\Users\\pedro\\Desktop\\Uni\\0pendientes\\4.2\\ISST\\glowapp\\chromedriver-win64/chromedriver.exe");
//     ChromeOptions options = new ChromeOptions();
//     options.addArguments("--headless"); // <-- modo invisible
//     options.addArguments("--disable-gpu"); // mejora compatibilidad
//     options.addArguments("--window-size=1920,1080"); // tamaño fijo

//     driver = new ChromeDriver(options);
//     js = (JavascriptExecutor) driver;
//     vars = new HashMap<String, Object>();
// }
