package tn.hemotn.lite.xml;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.StringReader;
import java.net.URL;

/**
 * Étape 4 : validation de poches.xml avec poches.xsd, puis interrogation avec XPath.
 * Tout vient du JDK (JAXP) : aucune dépendance à ajouter.
 */
public class XPathDemo {

    public static void main(String[] args) throws Exception {
        URL xml = XPathDemo.class.getResource("/xml/poches.xml");
        URL xsd = XPathDemo.class.getResource("/xml/poches.xsd");

        // 1. Charger le schéma XSD
        SchemaFactory sf = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        Schema schema = sf.newSchema(xsd);

        // 2. Valider le fichier XML : une exception est levée s'il ne respecte pas le XSD
        schema.newValidator().validate(new StreamSource(xml.toExternalForm()));
        System.out.println("Validation XSD de poches.xml : OK");

        // 3. Preuve que le XSD protège : une poche de 600 ml doit être refusée
        String pocheInvalide = """
                <stock date="2026-12-05">
                  <centre code="CRTS-SFX" ville="Sfax">
                    <poche numero="PS-0099">
                      <groupeSanguin>O-</groupeSanguin>
                      <volume>600</volume>
                      <datePrelevement>2026-12-01</datePrelevement>
                      <datePeremption>2027-01-12</datePeremption>
                      <statut>DISPONIBLE</statut>
                    </poche>
                  </centre>
                </stock>
                """;
        try {
            schema.newValidator().validate(new StreamSource(new StringReader(pocheInvalide)));
            System.out.println("Poche de 600 ml : acceptée (anormal !)");
        } catch (SAXException e) {
            System.out.println("Poche de 600 ml : refusée");
            System.out.println("   -> " + e.getMessage());
        }

        // 4. Charger le XML en mémoire (arbre DOM)
        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(xml.toExternalForm());

        // 5. Requêtes XPath
        XPath xpath = XPathFactory.newInstance().newXPath();
        System.out.println("=== Requêtes XPath ===");

        afficher(xpath, doc, "1. Poches O-                ",
                "//poche[groupeSanguin='O-']/@numero");

        afficher(xpath, doc, "2. Poches de moins de 300 ml",
                "//poche[volume < 300]/@numero");

        double total = (Double) xpath.evaluate("count(//poche)", doc, XPathConstants.NUMBER);
        System.out.println("3. Nombre total de poches    : " + (int) total);

        afficher(xpath, doc, "4. Poches du centre de Sfax ",
                "/stock/centre[@code='CRTS-SFX']/poche/@numero");
    }

    /** Exécute une requête XPath et affiche les valeurs trouvées, séparées par des virgules. */
    private static void afficher(XPath xpath, Document doc, String titre, String expression) throws Exception {
        NodeList noeuds = (NodeList) xpath.evaluate(expression, doc, XPathConstants.NODESET);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < noeuds.getLength(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(noeuds.item(i).getNodeValue());
        }
        System.out.println(titre + " : " + sb);
    }
}