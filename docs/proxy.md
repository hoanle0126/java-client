# HTTP proxy

To route traffic between the Java client and an Appium server through an HTTP proxy, configure a `java.net.Proxy`
on `AppiumClientConfig` and pass that configuration to the driver.

## Configuring a proxy

Pass `AppiumClientConfig` directly to any driver constructor such as `AndroidDriver`, `IOSDriver`, or `AppiumDriver`:

```java
import io.appium.java_client.AppiumClientConfig;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URI;

var proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress("proxy.example.com", 8080));
var config = AppiumClientConfig.defaultConfig()
        .baseUri(URI.create("http://appium-server:4723"))
        .proxy(proxy);

var options = new UiAutomator2Options()
        .setDeviceName("emulator-5554");

var driver = new AndroidDriver(config, options);
```

If you construct the command executor yourself (for example to supply a custom `HttpClient.Factory` or additional
commands), use `AppiumCommandExecutor` with `MobileCommand.commandRepository` so that Appium-specific commands
remain registered:

```java
import io.appium.java_client.MobileCommand;
import io.appium.java_client.remote.AppiumCommandExecutor;

var executor = new AppiumCommandExecutor(MobileCommand.commandRepository, config);
var driver = new AndroidDriver(executor, options);
```

## Proxy authentication

For proxies that require Basic authentication (`407 Proxy Authentication Required`), configure credentials on the
same `AppiumClientConfig`:

```java
import org.openqa.selenium.UsernameAndPassword;

var config = AppiumClientConfig.defaultConfig()
        .baseUri(URI.create("http://appium-server:4723"))
        .proxy(new Proxy(Proxy.Type.HTTP, new InetSocketAddress("proxy.example.com", 8080)))
        .authenticateAs(new UsernameAndPassword("proxy-user", "proxy-password"));
```

!!! note
    The default HTTP client is backed by `java.net.http.HttpClient`. When connecting to an `https://` Appium server
    through a proxy that requires Basic authentication for HTTP `CONNECT` tunneling, the JDK disables `Basic`
    tunneling authentication by default. To allow it, start the JVM with
    `-Djdk.http.auth.tunneling.disabledSchemes=""`.

## Notes

- The default `java.net.http.HttpClient` transport supports `Proxy.Type.HTTP` for HTTP proxying and `Proxy.NO_PROXY`
  for direct connections. `Proxy.Type.SOCKS` is not supported and falls back to a direct connection.
- `AppiumClientConfig.proxy(java.net.Proxy)` controls the HTTP connection from the Java client to the Appium server.
  It is separate from the WebDriver `proxy` session capability (`org.openqa.selenium.Proxy`, exposed via
  `SupportsProxyOption#setProxy` on options such as `GeckoOptions` and `SafariOptions`), which configures proxy
  settings inside the automated browser or session.
- When using the optional `java-client-selenium-bridge` artifact, the bridged Selenium driver inherits the proxy
  configured on the Appium driver's `AppiumClientConfig`. See [Selenium interoperability](selenium-bridge.md).
