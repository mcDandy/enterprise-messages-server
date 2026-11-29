import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.cert.CertificateFactory;
import java.util.regex.Pattern;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/** Imports public server resources into a temporary Android source checkout. */
public class ConfigureAndroidApk {
    private static Document parseXml(byte[] bytes) throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        return factory.newDocumentBuilder().parse(new ByteArrayInputStream(bytes));
    }

    private static String resource(Document document, String tag, String name) {
        var nodes = document.getDocumentElement().getChildNodes();
        String value = null;
        for (int i = 0; i < nodes.getLength(); i++) {
            if (nodes.item(i) instanceof Element element
                    && tag.equals(element.getTagName()) && name.equals(element.getAttribute("name"))) {
                if (value != null) throw new IllegalArgumentException("Duplicate resource: " + name);
                value = element.getTextContent();
            }
        }
        if (value == null) throw new IllegalArgumentException("Missing resource: " + name);
        return value;
    }

    private static String replaceResource(String xml, String tag, String name, String value) {
        var pattern = Pattern.compile("(<" + tag + "\\s+name=\"" + name + "\"\\s*>)[^<]*(</" + tag + ">)");
        var matcher = pattern.matcher(xml);
        if (!matcher.find()) throw new IllegalArgumentException("Missing resource: " + name);
        String result = xml.substring(0, matcher.start()) + matcher.group(1) + value
                + matcher.group(2) + xml.substring(matcher.end());
        if (matcher.find()) throw new IllegalArgumentException("Duplicate resource: " + name);
        return result;
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("Expected resource bundle and client checkout paths");
        Path bundle = Path.of(args[0]);
        Path client = Path.of(args[1]);
        var source = parseXml(Files.readAllBytes(bundle.resolve("values/server_config.xml")));
        String host = resource(source, "string", "server_host");
        String portText = resource(source, "integer", "server_port");
        if (!host.matches("[A-Za-z0-9.-]+")) throw new IllegalArgumentException("Invalid exported server host");
        if (!portText.matches("[0-9]{1,5}")) throw new IllegalArgumentException("Invalid exported server port");
        int port = Integer.parseInt(portText);
        if (port < 1 || port > 65535) throw new IllegalArgumentException("Invalid exported server port");

        Path certificate = bundle.resolve("raw/devserver.crt");
        byte[] pem = Files.readAllBytes(certificate);
        String pemText = new String(pem, StandardCharsets.US_ASCII);
        if (!pemText.strip().matches("-----BEGIN CERTIFICATE-----\\s+[A-Za-z0-9+/=\\s]+-----END CERTIFICATE-----")
                || CertificateFactory.getInstance("X.509").generateCertificates(new ByteArrayInputStream(pem)).size() != 1) {
            throw new IllegalArgumentException("Expected a single public PEM certificate");
        }

        Path resources = client.resolve("app/src/main/res");
        Path strings = resources.resolve("values/strings.xml");
        String content = Files.readString(strings);
        var original = parseXml(content.getBytes(StandardCharsets.UTF_8));
        resource(original, "string", "server_ip");
        resource(original, "integer", "server_port");
        content = replaceResource(content, "string", "server_ip", host);
        content = replaceResource(content, "integer", "server_port", Integer.toString(port));
        parseXml(content.getBytes(StandardCharsets.UTF_8));
        Path raw = resources.resolve("raw");
        Files.createDirectories(raw);
        Files.writeString(strings, content);
        Files.copy(certificate, raw.resolve("devserver.crt"), StandardCopyOption.REPLACE_EXISTING);
        System.out.printf("Configured Android client for https://%s:%d%n", host, port);
        if (host.equals("localhost") || host.equals("127.0.0.1")) {
            System.err.println("Warning: this address refers to the Android device itself.");
        }
    }
}
