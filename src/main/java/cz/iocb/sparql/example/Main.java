package cz.iocb.sparql.example;

import java.io.File;
import java.nio.file.Paths;
import org.apache.catalina.Wrapper;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.ContextResource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.images.builder.ImageFromDockerfile;
import org.testcontainers.utility.DockerImageName;



public class Main
{
    public static void main(String[] args) throws Exception
    {
        String dockerPath = "src/main/resources/docker";
        String imageName = new ImageFromDockerfile("sparql-example").withFileFromPath(".", Paths.get(dockerPath)).get();
        DockerImageName image = DockerImageName.parse(imageName).asCompatibleSubstituteFor("postgres");

        @SuppressWarnings("resource")
        PostgreSQLContainer<?> container = new PostgreSQLContainer<>(image);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try
            {
                container.stop();
            }
            catch(Throwable ignored)
            {
            }
        }));

        container.start();

        System.out.println("container started");

        Tomcat tomcat = new Tomcat();
        tomcat.enableNaming();
        tomcat.setPort(8080);
        tomcat.getConnector();

        File base = new File("target/tomcat");
        base.mkdirs();


        ContextResource datasource = new ContextResource();
        datasource.setName("jdbc");
        datasource.setAuth("Container");
        datasource.setType("javax.sql.DataSource");
        datasource.setScope("Sharable");
        datasource.setCloseMethod("close");
        datasource.setProperty("driverClassName", "org.postgresql.Driver");
        datasource.setProperty("url", container.getJdbcUrl());
        datasource.setProperty("username", container.getUsername());
        datasource.setProperty("password", container.getPassword());
        datasource.setProperty("factory", "org.apache.tomcat.jdbc.pool.DataSourceFactory");

        ContextResource config = new ContextResource();
        config.setName("config");
        config.setAuth("Container");
        config.setType("cz.iocb.sparql.example.ExampleDatabaseConfiguration");
        config.setSingleton(true);
        config.setProperty("factory", "cz.iocb.sparql.endpoint.SparqlDatabaseConfigurationFactory");
        config.setProperty("datasource", "jdbc");

        StandardContext context = (StandardContext) tomcat.addContext("", base.getAbsolutePath());
        context.setParentClassLoader(Main.class.getClassLoader());
        context.setSessionTimeout(30);
        context.setParentClassLoader(Main.class.getClassLoader());
        context.getNamingResources().addResource(datasource);
        context.getNamingResources().addResource(config);

        Wrapper servlet = context.createWrapper();
        servlet.setName("default");
        servlet.addInitParameter("resource", "config");
        servlet.addInitParameter("fetch-size", "0");
        servlet.setServletClass("cz.iocb.sparql.endpoint.EndpointServlet");
        servlet.setLoadOnStartup(1);
        servlet.setOverridable(true);

        servlet.setParentClassLoader(Main.class.getClassLoader());

        context.addChild(servlet);
        context.addServletMappingDecoded("/sparql", "default");

        tomcat.start();

        System.out.println("http://localhost:8080/sparql");

        tomcat.getServer().await();
    }
}
