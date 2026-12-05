# HemoTN Lite
Gestion des poches de sang : MySQL, JPA, XML/XSD/XPath, SOAP (JAX-WS) et REST (Jersey + Grizzly).

## Lancer
1. MySQL Workbench : exécute database/schema.sql puis database/data.sql
2. Mettre son mot de passe MySQL dans src/main/resources/META-INF/persistence.xml
3. Lance tn.hemotn.lite.Main
- Interface web : http://localhost:8080/
- API REST : http://localhost:8080/api/poches
- WSDL : http://localhost:8081/hemotn/soap?wsdl