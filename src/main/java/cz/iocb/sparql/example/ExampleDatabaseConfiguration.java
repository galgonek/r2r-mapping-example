package cz.iocb.sparql.example;

import static cz.iocb.sparql.engine.mapping.classes.BuiltinClasses.xsdDecimal;
import static cz.iocb.sparql.engine.mapping.classes.BuiltinClasses.xsdInt;
import static cz.iocb.sparql.engine.mapping.classes.BuiltinClasses.xsdLong;
import static cz.iocb.sparql.engine.mapping.classes.BuiltinClasses.xsdString;
import static cz.iocb.sparql.engine.mapping.classes.BuiltinDataTypes.xsdDecimalType;
import static cz.iocb.sparql.engine.mapping.classes.BuiltinDataTypes.xsdDoubleType;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;
import cz.iocb.sparql.engine.config.SparqlDatabaseConfiguration;
import cz.iocb.sparql.engine.database.Condition;
import cz.iocb.sparql.engine.database.Conditions;
import cz.iocb.sparql.engine.database.ConstantColumn;
import cz.iocb.sparql.engine.database.DatabaseSchema;
import cz.iocb.sparql.engine.database.Function;
import cz.iocb.sparql.engine.database.Table;
import cz.iocb.sparql.engine.database.TableColumn;
import cz.iocb.sparql.engine.mapping.ConstantIriMapping;
import cz.iocb.sparql.engine.mapping.ConstantLiteralMapping;
import cz.iocb.sparql.engine.mapping.JoinTableQuadMapping.JoinColumns;
import cz.iocb.sparql.engine.mapping.ParametrisedIriMapping;
import cz.iocb.sparql.engine.mapping.ParametrisedLiteralMapping;
import cz.iocb.sparql.engine.mapping.classes.BuiltinClasses;
import cz.iocb.sparql.engine.mapping.classes.DataType;
import cz.iocb.sparql.engine.mapping.classes.DateConstantZoneClass;
import cz.iocb.sparql.engine.mapping.classes.DateTimeConstantZoneClass;
import cz.iocb.sparql.engine.mapping.classes.EnumUserIriClass;
import cz.iocb.sparql.engine.mapping.classes.GeneralUserIriClass;
import cz.iocb.sparql.engine.mapping.classes.IntegerUserIriClass;
import cz.iocb.sparql.engine.mapping.classes.LangStringConstantTagClass;
import cz.iocb.sparql.engine.mapping.classes.ListUserIriClass;
import cz.iocb.sparql.engine.mapping.classes.LiteralClass;
import cz.iocb.sparql.engine.mapping.classes.MapUserIriClass;
import cz.iocb.sparql.engine.mapping.classes.StringUserIriClass;
import cz.iocb.sparql.engine.mapping.classes.UserIntBlankNodeClass;
import cz.iocb.sparql.engine.mapping.classes.UserIriClass;
import cz.iocb.sparql.engine.mapping.classes.UserLiteralClass;
import cz.iocb.sparql.engine.mapping.classes.UserStrBlankNodeClass;
import cz.iocb.sparql.engine.mapping.extension.FunctionDefinition;
import cz.iocb.sparql.engine.mapping.extension.ParameterDefinition;
import cz.iocb.sparql.engine.mapping.extension.ProcedureDefinition;
import cz.iocb.sparql.engine.mapping.extension.ResultDefinition;
import cz.iocb.sparql.engine.parser.model.IRI;
import cz.iocb.sparql.engine.parser.model.expression.Literal;



public class ExampleDatabaseConfiguration extends SparqlDatabaseConfiguration
{
    public ExampleDatabaseConfiguration(String service, DataSource connectionPool, DatabaseSchema schema)
            throws SQLException
    {
        super(service, connectionPool, schema);


        /*
         * IRI CLASSES
         */

        /* "standard" iri classes */

        UserIriClass integerIriClass = new IntegerUserIriClass("iri:integer", "integer",
                "http://example.com/iri/integer/ID", -4, "_SUFFIX");
        addIriClass(integerIriClass);

        UserIriClass stringIriClass = new StringUserIriClass("iri:string", "http://example.com/iri/string/",
                "G[0-9]{5}[A-Z]{2}", "_SUFFIX");
        addIriClass(stringIriClass);

        UserIriClass mapIriClass = new MapUserIriClass("iri:map", "integer", new Table("example", "iri_map"),
                new TableColumn("id"), new TableColumn("iri"), "http://example.com/iri/map/ID", ".*", "_SUFFIX");
        addIriClass(mapIriClass);

        UserIriClass enumIriClass = new EnumUserIriClass("iri:enum", "varchar", new HashMap<IRI, String>()
        {
            {
                put(new IRI("http://example.com/iri/enum#UnspecifiedFormat"), "UNSPECIFIED");
                put(new IRI("http://example.com/iri/enum#SMILES"), "SMILES");
                put(new IRI("http://example.com/iri/enum#MolFile"), "MOLFILE");
                put(new IRI("http://example.com/iri/enum#RGroup"), "RGROUP");
            }
        });
        addIriClass(enumIriClass);

        UserIriClass listIriClass = new ListUserIriClass("iri:list", new Table("example", "iri_list"),
                new TableColumn("iri"));
        addIriClass(listIriClass);


        /* sql-function-based iri class */

        UserIriClass generalIriClass = new GeneralUserIriClass("iri:general", "example", "twointiri",
                List.of("integer", "integer"), "http://example\\.com/iri/general/[1-9][0-9]*_[1-9][0-9]*",
                GeneralUserIriClass.SqlCheck.NEVER);
        addIriClass(generalIriClass);


        /* user iri class */

        UserIriClass myIriClass = new MyUserIriClass("iri:userclass", "http://example.com/my/ID",
                List.of("smallint", "integer"));
        addIriClass(myIriClass);



        /*
         * BLANK NODE CLASSES
         */

        UserIntBlankNodeClass intBlanknode = new UserIntBlankNodeClass();

        UserStrBlankNodeClass strBlanknode = new UserStrBlankNodeClass();



        /*
         * LITERAL CLASSES
         */

        /* lang class */

        LangStringConstantTagClass enLangTag = LangStringConstantTagClass.get("en");


        /* datatime class */

        DateTimeConstantZoneClass datetimeClass = DateTimeConstantZoneClass.get((int) TimeUnit.HOURS.toSeconds(1));


        /* date class */

        DateConstantZoneClass dateClass = DateConstantZoneClass.get(Integer.MIN_VALUE);


        /* user datatype */

        /*
        SELECT * WHERE { BIND("{01, 02}"^^<http://example.com/intarray> AS ?V) }
         */

        LiteralClass intarrayLiteral = UserLiteralClass.get("int[]", "operator(pg_catalog.=)",
                "operator(pg_catalog.!=)", new IRI("http://example.com/intarray"));
        DataType intarrayDataType = new DataType(intarrayLiteral, IntArray::valueOf);
        addDataType(intarrayDataType);



        /*
         * FUNCTIONS
         */

        /* function */

        /*
        PREFIX sql: <http://example.com/sql/>
        PREFIX xsd: <http://www.w3.org/2001/XMLSchema#>

        SELECT * WHERE { BIND(sql:repeat("str_", "4"^^xsd:int) AS ?V) }
         */

        FunctionDefinition repeatFunc = new FunctionDefinition("http://example.com/sql/repeat",
                new Function("pg_catalog", "repeat"), xsdString, List.of(xsdString, xsdInt), 2, false, true);

        addFunction(repeatFunc);



        /*
         * CONDITIONS
         */

        Condition condition = new Condition();
        condition.addIsNull(new TableColumn("col1"));
        condition.addIsNotNull(new TableColumn("col2"));
        condition.addAreEqual(new TableColumn("col1"), new ConstantColumn("1", "integer"));
        condition.addAreNotEqual(new TableColumn("col2"), new ConstantColumn("2", "integer"));

        Conditions conditions = new Conditions(false);
        conditions.add(condition);

        Conditions falseConditions = new Conditions(false);
        Conditions trueConditions = new Conditions(true);

        Conditions andConditions = Conditions.and(conditions, trueConditions);
        Conditions orConditions = Conditions.or(conditions, falseConditions);



        /*
         * RDF TERM MAPPING
         */
        ConstantIriMapping constIRI = new ConstantIriMapping(new IRI("http://example.com/iri/const"));

        ConstantLiteralMapping constLit = new ConstantLiteralMapping(BuiltinClasses.xsdDouble,
                new Literal(Double.toString(1.0), xsdDoubleType));

        ParametrisedIriMapping parIri = new ParametrisedIriMapping(mapIriClass, List.of(new TableColumn("id")));

        ParametrisedLiteralMapping parLit = new ParametrisedLiteralMapping(xsdInt, List.of(new TableColumn("id")));



        /*
         * QUAD MAPPINGS
         */

        /* simple */
        addQuadMapping(null, constIRI, constIRI, constIRI, constLit, trueConditions);

        addQuadMapping(new Table("example", "iri_map"), constIRI, parIri, constIRI, parLit, trueConditions);

        /* join */
        addQuadMapping(List.of(new Table("example", "iri_map"), new Table("example", "data")),
                List.of(new JoinColumns(new TableColumn("id"), new TableColumn("id"))), constIRI, parIri, constIRI,
                parLit, List.of(trueConditions, trueConditions));


        /*
         * PROCEDURES
         */

        /* simple procedure */

        /*
        PREFIX range: <http://example.com/range/>
        SELECT * WHERE { ?S range:generate [ range:from 1.0; range:to 5.0 ] }
        */

        ProcedureDefinition simpleProc = new ProcedureDefinition("http://example.com/range/generate",
                new Function("example", "range_table"));

        simpleProc.addParameter(new ParameterDefinition("http://example.com/range/from", xsdDecimal, null));
        simpleProc.addParameter(new ParameterDefinition("http://example.com/range/to", xsdDecimal, null));
        simpleProc.addParameter(
                new ParameterDefinition("http://example.com/range/step", xsdDecimal, new Literal("1", xsdDecimalType)));

        simpleProc.addResult(new ResultDefinition(null, xsdDecimal, "value"));

        addProcedure(simpleProc);



        /* multi-column procedure */

        /*
        PREFIX range: <http://example.com/range/>
        SELECT * WHERE { [ range:value ?S; range:index ?I ] range:generateWithIndexes [ range:from 1.0; range:to 5.0; range:step 2.0 ] }
        */

        ProcedureDefinition multiProc = new ProcedureDefinition("http://example.com/range/generateWithIndexes",
                new Function("example", "range_table"));

        multiProc.addParameter(new ParameterDefinition("http://example.com/range/from", xsdDecimal, null));
        multiProc.addParameter(new ParameterDefinition("http://example.com/range/to", xsdDecimal, null));
        multiProc.addParameter(
                new ParameterDefinition("http://example.com/range/step", xsdDecimal, new Literal("1", xsdDecimalType)));

        multiProc.addResult(new ResultDefinition("http://example.com/range/index", xsdLong, "row_no"));
        multiProc.addResult(new ResultDefinition("http://example.com/range/value", xsdDecimal, "value"));
        addProcedure(multiProc);
    }
}
