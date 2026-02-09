package cz.iocb.sparql.example;



public class IntArray
{
    final private int[] value;


    IntArray(int[] value)
    {
        this.value = value;
    }


    public static IntArray valueOf(String literal)
    {
        String patern = " *\\{ *([0-9]+ *(, *[0-9]+ *)*)?\\} *";

        if(!literal.matches(patern))
            return null;

        String[] parts = literal.replaceAll("[{}]", " ").trim().split(",");

        int[] value = new int[parts.length];

        for(int i = 0; i < parts.length; i++)
            value[i] = Integer.valueOf(parts[i].trim());

        return new IntArray(value);
    }


    @Override
    public String toString()
    {
        StringBuilder builder = new StringBuilder();

        builder.append("{");

        for(int i = 0; i < value.length; i++)
        {
            if(i > 0)
                builder.append(",");

            builder.append(value[i]);
        }

        builder.append("}");

        return builder.toString();
    }
}
