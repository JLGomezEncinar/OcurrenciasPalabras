package iessanalberto.dam2;



import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;



/****************************************************************************************************************************************
 *   APLICACIÓN: "OcurrenciasPalabras"                                                                                                  *
 ****************************************************************************************************************************************
 *   PROGRAMACIÓN DE SERVICIOS Y PROCESOS 2DAM  -  Eclipse IDE for Java Developers v2021-09 (4.21.0)                                    *
 ****************************************************************************************************************************************
 *   @author  S.García                                                                                                                  *
 *   @version 1.0 - Versión inicial del algoritmo.                                                                                      *
 *   @since   18NOV2025                                                                                                                 *
 ****************************************************************************************************************************************
 *   COMENTARIOS:                                                                                                                       *
 *        - Tarea Seccionador: Va cogiendo palabra por palabra del TEXTO y las deja en Buzon.                                           *
 *        - Tarea Buscador: Cuenta el número de apariciones de la palbra en el TEXTO.                                                   *
 *        - Tarea Impresor: Va Imprimiendo por pantalla el número de apariciones de cada palabra del TEXTO.                             *
 *        - Para que cuente bien las ocurrencias de la primera palabra, el TEXTO debe comenzar por un espacio en blanco.                *
 ****************************************************************************************************************************************/
class OcurrenciasPalabras
{

    // Constantes de clase (todos los tiempos están en milisegundos).
    public static final String TEXTO =
            (" " +   // Para que cuente bien las ocurrencias de la primera palabra, el TEXTO debe comenzar por un espacio en blanco.
                    "En un lugar de la Mancha de cuyo nombre no quiero acordarme, no ha mucho tiempo que vivía un hidalgo de " +
                    "los de lanza en astillero, adarga antigua, rocín flaco y galgo corredor. Una olla de algo más vaca que carnero, "+
                    "salpicón las más noches, duelos y quebrantos los sábados, lentejas los viernes, algún palomino de añadidura los " +
                    "domingos, consumían las tres partes de su hacienda. El resto della concluían sayo de velarte, calzas de velludo " +
                    "para las fiestas con sus pantuflos de lo mismo, los días de entre semana se honraba con su vellori de lo más fino. " +
                    "Tenía en su casa una ama que pasaba de los cuarenta, y una sobrina que no llegaba a los veinte, y un mozo de campo " +
                    "y plaza, que así ensillaba el rocín como tomaba la podadera. Frisaba la edad de nuestro hidalgo con los cincuenta años, " +
                    "era de complexión recia, seco de carnes, enjuto de rostro; gran madrugador y amigo de la caza. Quieren decir que tenía el " +
                    "sobrenombre de Quijada o Quesada (que en esto hay alguna diferencia en los autores que deste caso escriben), aunque por " +
                    "conjeturas verosímiles se deja entender que se llama Quijana; pero esto importa poco a nuestro cuento; basta que en la " +
                    "narración dél no se salga un punto de la verdad. Es, pues, de saber, que este sobredicho hidalgo, los ratos que estaba " +
                    "ocioso (que eran los más del año) se daba a leer libros de caballerías con tanta afición y gusto, que olvidó casi de todo " +
                    "punto el ejercicio de la caza, y aun la administración de su hacienda; y llegó a tanto su curiosidad y desatino en esto, " +
                    "que vendió muchas hanegas de tierra de sembradura, para comprar libros de caballerías en que leer; y así llevó a su casa" +
                    "todos cuantos pudo haber dellos; y de todos ningunos le parecían tan bien como los que compuso el famoso Feliciano de " +
                    "Silva: porque la claridad de su prosa, y aquellas intrincadas razones suyas, le parecían de perlas; y más cuando llegaba " +
                    "a leer aquellos requiebros y cartas de desafío, donde en muchas partes hallaba escrito: la razón de la sinrazón que a mi " +
                    "razón se hace, de tal manera mi razón enflaquece, que con razón me quejo de la vuestra fermosura, y también cuando leía: " +
                    "los altos cielos que de vuestra divinidad divinamente con las estrellas se fortifican, y os hacen merecedora del " +
                    "merecimiento que merece la vuestra grandeza.").toUpperCase()   // Para evitar que distinga entre mayúsculas y minúsculas.
                    .replaceAll("[().,;:]", "");   // Para evitar que no detecte las palabras acompañadas de estos carácteres.
    public static final String[] TEXTO_PALABRAS = TEXTO.split(" ");
    public static final int NUMERO_HILOS = 3;

    public static final int RETRASO_SECCIONADOR=0;
    public static final int CADENCIA_SECCIONADOR=1_000;

    public static final int RETRASO_BUSCADOR=250;
    public static final int CADENCIA_BUSCADOR=1_000;

    public static final int RETRASO_IMPRESOR=500;
    public static final int CADENCIA_IMPRESOR=1_000;


    // Atributos de clase.
    volatile Buzon a_Buzon = new Buzon();   // Objeto para intercambio de mensajes.


    // Métodos de clase.
    public static void main(final String... args)
    {

        long l_TiempoInicial = System.currentTimeMillis();
        OcurrenciasPalabras l_Aplicacion = new OcurrenciasPalabras();

        // Crea un pool de tantos hilos como tareas tengamos en paralelo.
        ScheduledExecutorService l_EjecutorPlan = Executors.newScheduledThreadPool(NUMERO_HILOS);

        // Crea un objeto Runnable diferente para cada tarea.
        Runnable l_Seccionador = new Seccionador(l_Aplicacion.a_Buzon);
        Runnable l_Buscador = new Buscador(l_Aplicacion.a_Buzon);
        Runnable l_Impresor = new Impresor(l_Aplicacion.a_Buzon);

        // Programar el ejecutor con la parametrización de cada una de las tres tareas.
        l_EjecutorPlan.scheduleWithFixedDelay(l_Seccionador, RETRASO_SECCIONADOR, CADENCIA_SECCIONADOR, TimeUnit.MILLISECONDS);
        l_EjecutorPlan.scheduleWithFixedDelay(l_Buscador, RETRASO_BUSCADOR, CADENCIA_BUSCADOR, TimeUnit.MILLISECONDS);
        l_EjecutorPlan.scheduleWithFixedDelay(l_Impresor, RETRASO_IMPRESOR, CADENCIA_IMPRESOR, TimeUnit.MILLISECONDS);

        // Esperamos tantos segundos como palabras hay que procesar.
        try   {
            l_EjecutorPlan.awaitTermination(TEXTO_PALABRAS.length, TimeUnit.SECONDS);
        }
        catch (InterruptedException p_Excepcion)
        {
            System.out.println("ERROR: Ha fallado awaitTermination() del main() con error: " + p_Excepcion);
        }

        // Terminar: no se admiten nuevas tareas, y se finalizan las que aún estén en ejecución.
        l_EjecutorPlan.shutdown();

        System.out.println("\r> Palabras procesadas: " + TEXTO_PALABRAS.length);
        System.out.println("> Tiempo de ejecución: " + (System.currentTimeMillis()-l_TiempoInicial) + "ms\r");

    }   // main()


}   // OcurrenciasPalabras




class Seccionador implements Runnable
{

    private Buzon a_Buzon = null;   //  Buzón para intercambio de información entre objetos.
    private int a_IndicePalabra = 0;   // Ignoramos la primera palabra por ser el espacio inicial del texto.

    public Seccionador(Buzon p_Buzon)
    {
        a_Buzon = p_Buzon;
    }   // Seccionador()

    @Override
    public void run()
    {

        if (++a_IndicePalabra < OcurrenciasPalabras.TEXTO_PALABRAS.length)   // Si quedan palabras por procesar.
            a_Buzon.setPalabraActual(OcurrenciasPalabras.TEXTO_PALABRAS[a_IndicePalabra]);
        else
            a_Buzon.setPalabraActual(null);

    }   //run()

}   // Seccionador




class Buscador implements Runnable
{

    private Buzon a_Buzon = null;


    public  Buscador(Buzon p_Buzon)
    {
        a_Buzon = p_Buzon;
    }   //Buscador()

    @Override
    public void run()
    {

        String[] l_TextoSeccionado = null;
        String l_PalabraActual = a_Buzon.getPalabraActual();
        int l_NumeroOcurrencias = 0 ;

        if (l_PalabraActual != null)   // Si quedan palabras por procesar.
            l_NumeroOcurrencias = ((OcurrenciasPalabras.TEXTO).split(" " + l_PalabraActual + " ")).length;
        else
            l_NumeroOcurrencias = 1;

        a_Buzon.setOcurrenciasPalabraActual(l_NumeroOcurrencias-1);

    }   //run()

}   // Buscador




class Impresor implements Runnable
{

    private Buzon a_Buzon = null;


    public Impresor (Buzon p_Buzon)
    {
        a_Buzon = p_Buzon;
    }   // Impresor()


    @Override
    public void run()
    {
        // Imprimimos por pantalla la información que hay en el Buzon.
        if (a_Buzon.getPalabraActual() != null)   // Si quedan palabras por procesar.
            System.out.println(a_Buzon.getPalabraActual() + ": " + a_Buzon.getOcurrenciasPalabraActual());
    }   // run()

}   // Impresor




class Buzon
{

    // Atributos de clase.
    private String a_PalabraActual = null;
    private int a_OcurrenciasPalabraActual = 0;

    // Métodos de clase.
    public void setPalabraActual(String p_PalabraActual)
    {
        a_PalabraActual = p_PalabraActual;
    }   // setPalabraActual()

    public String getPalabraActual()
    {
        return(a_PalabraActual);
    }   // getPalabraActual()

    public void setOcurrenciasPalabraActual(int p_Ocurrencias)
    {
        a_OcurrenciasPalabraActual = p_Ocurrencias;
    }   // setOcurrenciasPalabraActual()

    public int getOcurrenciasPalabraActual()
    {
        return(a_OcurrenciasPalabraActual);
    }   // getOcurrenciasPalabraActual()

}   // Buzon