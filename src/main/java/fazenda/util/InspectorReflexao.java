package fazenda.util;

import fazenda.connection.Fazenda;
import fazenda.data.BancoDados;
import fazenda.exception.FazendaException;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class InspectorReflexao {
    private static final String PACOTE_RAIZ = "fazenda";
    private static final int PROFUNDIDADE_PADRAO = 6;
    private static final String LINHA = "============================================================";

    private InspectorReflexao() {
    }

    public static List<Class<?>> descobrirClasses() {
        return descobrirClasses(PACOTE_RAIZ);
    }

    public static List<Class<?>> descobrirClasses(String pacoteRaiz) {
        Set<Class<?>> encontradas = new LinkedHashSet<>();
        String caminho = pacoteRaiz.replace('.', '/');
        ClassLoader loader = InspectorReflexao.class.getClassLoader();

        try {
            Enumeration<URL> recursos = loader.getResources(caminho);
            while(recursos.hasMoreElements()) {
                URL url = recursos.nextElement();
                if(url.getProtocol().equals("file")) {
                    varrerDiretorio(new File(url.toURI()), pacoteRaiz, loader, encontradas);
                } else if(url.getProtocol().equals("jar")) {
                    varrerJar(url, caminho, loader, encontradas);
                }
            }
            if(encontradas.isEmpty()) {
                varrerLocalDestaClasse(caminho, loader, encontradas);
            }
        } catch(IOException | URISyntaxException e) {
            System.out.println("Erro ao varrer o projeto: " + e.getMessage());
        }

        List<Class<?>> lista = new ArrayList<>(encontradas);
        lista.sort(Comparator.comparing(Class::getName));
        return lista;
    }

    private static void varrerLocalDestaClasse(String caminho, ClassLoader loader, Set<Class<?>> destino) throws IOException, URISyntaxException {
        if(InspectorReflexao.class.getProtectionDomain().getCodeSource() == null) {
            return;
        }
        File local = new File(InspectorReflexao.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        if(local.isDirectory()) {
            varrerDiretorio(new File(local, caminho), caminho.replace('/', '.'), loader, destino);
        } else if(local.isFile()) {
            try(JarFile jar = new JarFile(local)) {
                Enumeration<JarEntry> entradas = jar.entries();
                while(entradas.hasMoreElements()) {
                    String nome = entradas.nextElement().getName();
                    if(nome.startsWith(caminho + "/") && nome.endsWith(".class")) {
                        carregar(nome.substring(0, nome.length() - 6).replace('/', '.'), loader, destino);
                    }
                }
            }
        }
    }

    private static void varrerDiretorio(File diretorio, String pacote, ClassLoader loader, Set<Class<?>> destino) {
        File[] arquivos = diretorio.listFiles();
        if(arquivos == null) {
            return;
        }
        for(File arquivo : arquivos) {
            if(arquivo.isDirectory()) {
                varrerDiretorio(arquivo, pacote + "." + arquivo.getName(), loader, destino);
            } else if(arquivo.getName().endsWith(".class")) {
                String nomeSimples = arquivo.getName().substring(0, arquivo.getName().length() - 6);
                carregar(pacote + "." + nomeSimples, loader, destino);
            }
        }
    }

    private static void varrerJar(URL url, String caminho, ClassLoader loader, Set<Class<?>> destino) throws IOException {
        JarURLConnection conexao = (JarURLConnection) url.openConnection();
        conexao.setUseCaches(false);
        try(JarFile jar = conexao.getJarFile()) {
            Enumeration<JarEntry> entradas = jar.entries();
            while(entradas.hasMoreElements()) {
                String nome = entradas.nextElement().getName();
                if(nome.startsWith(caminho + "/") && nome.endsWith(".class")) {
                    String nomeClasse = nome.substring(0, nome.length() - 6).replace('/', '.');
                    carregar(nomeClasse, loader, destino);
                }
            }
        }
    }

    private static void carregar(String nomeClasse, ClassLoader loader, Set<Class<?>> destino) {
        if(nomeClasse.endsWith("package-info") || nomeClasse.endsWith("module-info")) {
            return;
        }
        try {
            Class<?> c = Class.forName(nomeClasse, false, loader);
            if(!c.isAnonymousClass() && !c.isSynthetic()) {
                destino.add(c);
            }
        } catch(ClassNotFoundException | LinkageError e) {
            System.out.println("Nao foi possivel carregar " + nomeClasse + ": " + e);
        }
    }

    public static Class<?> buscarClasse(String nome) {
        for(Class<?> c : descobrirClasses()) {
            if(c.getName().equals(nome) || c.getSimpleName().equalsIgnoreCase(nome)) {
                return c;
            }
        }
        return null;
    }

    public static String relatorioCompleto() {
        List<Class<?>> classes = descobrirClasses();
        StringBuilder sb = new StringBuilder();
        sb.append(titulo("INSPETOR DE REFLEXAO - PROJETO " + PACOTE_RAIZ.toUpperCase()));
        sb.append(resumo(classes)).append('\n');
        sb.append(hierarquia(classes)).append('\n');
        sb.append(interfaces(classes)).append('\n');
        sb.append(associacoes(classes)).append('\n');
        sb.append(titulo("DETALHES DAS CLASSES"));

        String pacoteAtual = "";
        for(Class<?> c : classes) {
            if(!c.getPackageName().equals(pacoteAtual)) {
                pacoteAtual = c.getPackageName();
                sb.append("\n##### pacote ").append(pacoteAtual).append(" #####\n\n");
            }
            sb.append(inspecionarClasse(c)).append('\n');
        }
        return sb.toString();
    }

    public static String resumo() {
        return resumo(descobrirClasses());
    }

    private static String resumo(List<Class<?>> classes) {
        int concretas = 0;
        int abstratas = 0;
        int interfaces = 0;
        int enums = 0;
        int campos = 0;
        int construtores = 0;
        int metodos = 0;
        Map<String, Integer> porPacote = new TreeMap<>();
        List<String> pontosDeEntrada = new ArrayList<>();

        for(Class<?> c : classes) {
            if(c.isInterface()) {
                interfaces++;
            } else if(c.isEnum()) {
                enums++;
            } else if(Modifier.isAbstract(c.getModifiers())) {
                abstratas++;
            } else {
                concretas++;
            }
            campos += camposDe(c).size();
            construtores += c.getDeclaredConstructors().length;
            metodos += metodosDe(c).size();
            porPacote.merge(c.getPackageName(), 1, Integer::sum);
            if(temMain(c)) {
                pontosDeEntrada.add(c.getName());
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append(titulo("RESUMO"));
        sb.append("Total de tipos      : ").append(classes.size()).append('\n');
        sb.append("  classes concretas : ").append(concretas).append('\n');
        sb.append("  classes abstratas : ").append(abstratas).append('\n');
        sb.append("  interfaces        : ").append(interfaces).append('\n');
        sb.append("  enums             : ").append(enums).append('\n');
        sb.append("Campos              : ").append(campos).append('\n');
        sb.append("Construtores        : ").append(construtores).append('\n');
        sb.append("Metodos             : ").append(metodos).append('\n');
        sb.append("Pontos de entrada   : ").append(pontosDeEntrada.isEmpty() ? "nenhum" : String.join(", ", pontosDeEntrada)).append('\n');
        sb.append("\nTipos por pacote:\n");
        for(Map.Entry<String, Integer> e : porPacote.entrySet()) {
            sb.append("  ").append(e.getKey()).append(" -> ").append(e.getValue()).append('\n');
        }
        return sb.toString();
    }

    public static String hierarquia() {
        return hierarquia(descobrirClasses());
    }

    private static String hierarquia(List<Class<?>> classes) {
        Set<Class<?>> doProjeto = new LinkedHashSet<>(classes);
        List<Class<?>> raizes = new ArrayList<>();
        for(Class<?> c : classes) {
            if(!c.isInterface() && !doProjeto.contains(c.getSuperclass())) {
                raizes.add(c);
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append(titulo("HIERARQUIA DE CLASSES"));
        for(Class<?> raiz : raizes) {
            Class<?> pai = raiz.getSuperclass();
            sb.append(rotuloHierarquia(raiz));
            if(pai != null && pai != Object.class) {
                sb.append("  (extends ").append(pai.getSimpleName()).append(" de fora do projeto)");
            }
            sb.append('\n');
            desenharFilhos(raiz, classes, "", sb);
        }
        return sb.toString();
    }

    private static void desenharFilhos(Class<?> pai, List<Class<?>> classes, String prefixo, StringBuilder sb) {
        List<Class<?>> filhos = new ArrayList<>();
        for(Class<?> c : classes) {
            if(!c.isInterface() && c.getSuperclass() == pai) {
                filhos.add(c);
            }
        }
        for(int i = 0; i < filhos.size(); i++) {
            boolean ultimo = (i == filhos.size() - 1);
            sb.append(prefixo).append(ultimo ? "\\-- " : "+-- ").append(rotuloHierarquia(filhos.get(i))).append('\n');
            desenharFilhos(filhos.get(i), classes, prefixo + (ultimo ? "    " : "|   "), sb);
        }
    }

    private static String rotuloHierarquia(Class<?> c) {
        StringBuilder sb = new StringBuilder(c.getSimpleName());
        if(Modifier.isAbstract(c.getModifiers())) {
            sb.append(" <abstract>");
        }
        Class<?>[] implementadas = c.getInterfaces();
        if(implementadas.length > 0) {
            List<String> nomes = new ArrayList<>();
            for(Class<?> i : implementadas) {
                nomes.add(i.getSimpleName());
            }
            sb.append(" [implements ").append(String.join(", ", nomes)).append("]");
        }
        return sb.toString();
    }

    public static String interfaces() {
        return interfaces(descobrirClasses());
    }

    private static String interfaces(List<Class<?>> classes) {
        StringBuilder sb = new StringBuilder();
        sb.append(titulo("INTERFACES E QUEM AS IMPLEMENTA (inclui heranca)"));
        boolean achou = false;
        for(Class<?> iface : classes) {
            if(!iface.isInterface()) {
                continue;
            }
            achou = true;
            List<String> implementadores = new ArrayList<>();
            for(Class<?> c : classes) {
                if(c != iface && !c.isInterface() && iface.isAssignableFrom(c)) {
                    implementadores.add(c.getSimpleName() + (Modifier.isAbstract(c.getModifiers()) ? " (abstract)" : ""));
                }
            }
            sb.append(iface.getSimpleName()).append(" <- ");
            sb.append(implementadores.isEmpty() ? "ninguem" : String.join(", ", implementadores)).append('\n');
        }
        if(!achou) {
            sb.append("Nenhuma interface no projeto.\n");
        }
        return sb.toString();
    }

    public static String associacoes() {
        return associacoes(descobrirClasses());
    }

    private static String associacoes(List<Class<?>> classes) {
        Set<Class<?>> doProjeto = new LinkedHashSet<>(classes);
        StringBuilder sb = new StringBuilder();
        sb.append(titulo("ASSOCIACOES (campos que referenciam outras classes do projeto)"));
        for(Class<?> c : classes) {
            for(Field f : camposDe(c)) {
                Set<Class<?>> usados = new LinkedHashSet<>();
                coletarTipos(f.getGenericType(), doProjeto, usados);
                usados.remove(c);
                if(!usados.isEmpty()) {
                    List<String> nomes = new ArrayList<>();
                    for(Class<?> u : usados) {
                        nomes.add(u.getSimpleName());
                    }
                    sb.append(c.getSimpleName()).append(".").append(f.getName());
                    sb.append(" : ").append(simplificar(f.getGenericType().getTypeName()));
                    sb.append("  ->  ").append(String.join(", ", nomes)).append('\n');
                }
            }
        }
        return sb.toString();
    }

    private static void coletarTipos(Type tipo, Set<Class<?>> doProjeto, Set<Class<?>> destino) {
        if(tipo instanceof Class) {
            Class<?> c = (Class<?>) tipo;
            if(c.isArray()) {
                coletarTipos(c.getComponentType(), doProjeto, destino);
            } else if(doProjeto.contains(c)) {
                destino.add(c);
            }
        } else if(tipo instanceof ParameterizedType) {
            ParameterizedType p = (ParameterizedType) tipo;
            coletarTipos(p.getRawType(), doProjeto, destino);
            for(Type argumento : p.getActualTypeArguments()) {
                coletarTipos(argumento, doProjeto, destino);
            }
        } else if(tipo instanceof GenericArrayType) {
            coletarTipos(((GenericArrayType) tipo).getGenericComponentType(), doProjeto, destino);
        } else if(tipo instanceof WildcardType) {
            WildcardType w = (WildcardType) tipo;
            for(Type limite : w.getUpperBounds()) {
                coletarTipos(limite, doProjeto, destino);
            }
            for(Type limite : w.getLowerBounds()) {
                coletarTipos(limite, doProjeto, destino);
            }
        } else if(tipo instanceof TypeVariable) {
            for(Type limite : ((TypeVariable<?>) tipo).getBounds()) {
                coletarTipos(limite, doProjeto, destino);
            }
        }
    }

    public static String inspecionarClasse(Class<?> c) {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(tipoDe(c)).append("] ").append(c.getName()).append('\n');

        String modificadores = modificadoresDaClasse(c);
        if(!modificadores.isEmpty()) {
            sb.append("  modificadores : ").append(modificadores).append('\n');
        }
        if(c.getTypeParameters().length > 0) {
            sb.append("  genericos     : <").append(parametrosDeTipo(c)).append(">\n");
        }
        if(!c.isInterface() && c.getGenericSuperclass() != null && c.getSuperclass() != Object.class) {
            sb.append("  extends       : ").append(simplificar(c.getGenericSuperclass().getTypeName())).append('\n');
        }
        Type[] implementadas = c.getGenericInterfaces();
        if(implementadas.length > 0) {
            sb.append(c.isInterface() ? "  extends       : " : "  implements    : ");
            sb.append(juntarTipos(implementadas)).append('\n');
        }
        if(c.getEnclosingClass() != null) {
            sb.append("  declarada em  : ").append(c.getEnclosingClass().getSimpleName()).append('\n');
        }

        List<Field> campos = camposDe(c);
        sb.append("  Campos (").append(campos.size()).append("):\n");
        boolean lerConstantes = !temMain(c);
        for(Field f : campos) {
            sb.append("    - ").append(descreverCampo(f, lerConstantes)).append('\n');
        }

        Constructor<?>[] construtores = c.getDeclaredConstructors();
        List<Constructor<?>> listaConstrutores = new ArrayList<>(List.of(construtores));
        listaConstrutores.removeIf(Constructor::isSynthetic);
        listaConstrutores.sort(Comparator.comparingInt(Constructor::getParameterCount));
        sb.append("  Construtores (").append(listaConstrutores.size()).append("):\n");
        for(Constructor<?> k : listaConstrutores) {
            sb.append("    - ").append(descreverConstrutor(k)).append('\n');
        }

        List<Method> metodos = metodosDe(c);
        sb.append("  Metodos (").append(metodos.size()).append("):\n");
        for(Method m : metodos) {
            sb.append("    - ").append(descreverMetodo(m)).append('\n');
        }
        return sb.toString();
    }

    private static List<Field> camposDe(Class<?> c) {
        List<Field> lista = new ArrayList<>();
        for(Field f : c.getDeclaredFields()) {
            if(!f.isSynthetic()) {
                lista.add(f);
            }
        }
        return lista;
    }

    private static List<Method> metodosDe(Class<?> c) {
        List<Method> lista = new ArrayList<>();
        for(Method m : c.getDeclaredMethods()) {
            if(!m.isSynthetic() && !m.isBridge()) {
                lista.add(m);
            }
        }
        lista.sort(Comparator.comparing(Method::getName).thenComparingInt(Method::getParameterCount));
        return lista;
    }

    private static String descreverCampo(Field f, boolean lerConstantes) {
        StringBuilder sb = new StringBuilder();
        String mods = Modifier.toString(f.getModifiers() & Modifier.fieldModifiers());
        if(!mods.isEmpty()) {
            sb.append(mods).append(' ');
        }
        sb.append(simplificar(f.getGenericType().getTypeName())).append(' ').append(f.getName());

        boolean constante = Modifier.isStatic(f.getModifiers()) && Modifier.isFinal(f.getModifiers());
        if(lerConstantes && constante && (f.getType().isPrimitive() || f.getType() == String.class)) {
            try {
                f.setAccessible(true);
                Object valor = f.get(null);
                sb.append(" = ").append(f.getType() == String.class ? "\"" + valor + "\"" : String.valueOf(valor));
            } catch(RuntimeException | IllegalAccessException | ExceptionInInitializerError e) {
                sb.append(" = <ilegivel>");
            }
        }
        return sb.toString();
    }

    private static String descreverConstrutor(Constructor<?> k) {
        StringBuilder sb = new StringBuilder();
        String mods = Modifier.toString(k.getModifiers() & Modifier.constructorModifiers());
        if(!mods.isEmpty()) {
            sb.append(mods).append(' ');
        }
        sb.append(k.getDeclaringClass().getSimpleName()).append('(').append(parametros(k.getParameters())).append(')');
        sb.append(excecoes(k.getGenericExceptionTypes()));
        return sb.toString();
    }

    private static String descreverMetodo(Method m) {
        StringBuilder sb = new StringBuilder();
        String mods = Modifier.toString(m.getModifiers() & Modifier.methodModifiers());
        if(m.isDefault()) {
            mods = ("default " + mods).trim();
        }
        if(!mods.isEmpty()) {
            sb.append(mods).append(' ');
        }
        sb.append(simplificar(m.getGenericReturnType().getTypeName())).append(' ');
        sb.append(m.getName()).append('(').append(parametros(m.getParameters())).append(')');
        sb.append(excecoes(m.getGenericExceptionTypes()));
        return sb.toString();
    }

    private static String parametros(Parameter[] parametros) {
        List<String> partes = new ArrayList<>();
        for(Parameter p : parametros) {
            String tipo = simplificar(p.getParameterizedType().getTypeName());
            partes.add(p.isNamePresent() ? tipo + " " + p.getName() : tipo);
        }
        return String.join(", ", partes);
    }

    private static String excecoes(Type[] tipos) {
        if(tipos.length == 0) {
            return "";
        }
        return " throws " + juntarTipos(tipos);
    }

    private static String juntarTipos(Type[] tipos) {
        List<String> nomes = new ArrayList<>();
        for(Type t : tipos) {
            nomes.add(simplificar(t.getTypeName()));
        }
        return String.join(", ", nomes);
    }

    private static String parametrosDeTipo(Class<?> c) {
        List<String> partes = new ArrayList<>();
        for(TypeVariable<?> v : c.getTypeParameters()) {
            Type[] limites = v.getBounds();
            if(limites.length == 1 && limites[0] == Object.class) {
                partes.add(v.getName());
            } else {
                partes.add(v.getName() + " extends " + juntarTipos(limites).replace(", ", " & "));
            }
        }
        return String.join(", ", partes);
    }

    private static String tipoDe(Class<?> c) {
        if(c.isAnnotation()) {
            return "annotation";
        } else if(c.isInterface()) {
            return "interface";
        } else if(c.isEnum()) {
            return "enum";
        } else if(c.isRecord()) {
            return "record";
        } else if(Modifier.isAbstract(c.getModifiers())) {
            return "classe abstrata";
        }
        return "classe";
    }

    private static String modificadoresDaClasse(Class<?> c) {
        int mods = c.getModifiers() & Modifier.classModifiers();
        if(c.isInterface()) {
            mods &= ~Modifier.ABSTRACT;
        }
        return Modifier.toString(mods);
    }

    private static boolean temMain(Class<?> c) {
        try {
            Method m = c.getDeclaredMethod("main", String[].class);
            return Modifier.isStatic(m.getModifiers());
        } catch(NoSuchMethodException | LinkageError e) {
            return false;
        }
    }

    private static String simplificar(String nomeTipo) {
        return nomeTipo.replaceAll("\\b(?:[a-z_][a-zA-Z0-9_]*\\.)+", "");
    }

    private static String titulo(String texto) {
        return LINHA + "\n" + texto + "\n" + LINHA + "\n";
    }

    public static String inspecionarObjeto(Object objeto) {
        return inspecionarObjeto(objeto, PROFUNDIDADE_PADRAO);
    }

    public static String inspecionarObjeto(Object objeto, int profundidadeMaxima) {
        StringBuilder sb = new StringBuilder();
        Set<Object> visitados = Collections.newSetFromMap(new IdentityHashMap<>());
        descrever(objeto, 0, profundidadeMaxima, visitados, sb);
        return sb.toString();
    }

    private static void descrever(Object valor, int nivel, int maximo, Set<Object> visitados, StringBuilder sb) {
        if(valor == null) {
            sb.append("null");
            return;
        }
        Class<?> c = valor.getClass();

        if(valor instanceof String) {
            sb.append('"').append(valor).append('"');
            return;
        }
        if(valor instanceof Character) {
            sb.append('\'').append(valor).append('\'');
            return;
        }
        if(valor instanceof Number || valor instanceof Boolean || valor instanceof Enum) {
            sb.append(valor);
            return;
        }

        boolean colecao = valor instanceof Collection || valor instanceof Map || c.isArray();
        if(!colecao && c.getName().startsWith("java")) {
            sb.append(valor);
            return;
        }
        if(!visitados.add(valor)) {
            sb.append("<ja visitado: ").append(c.getSimpleName()).append('>');
            return;
        }

        try {
            if(nivel >= maximo) {
                sb.append(c.getSimpleName()).append(" {...}");
            } else if(c.isArray()) {
                descreverArray(valor, nivel, maximo, visitados, sb);
            } else if(valor instanceof Collection) {
                descreverColecao((Collection<?>) valor, nivel, maximo, visitados, sb);
            } else if(valor instanceof Map) {
                descreverMapa((Map<?, ?>) valor, nivel, maximo, visitados, sb);
            } else {
                descreverCampos(valor, nivel, maximo, visitados, sb);
            }
        } finally {
            visitados.remove(valor);
        }
    }

    private static void descreverCampos(Object objeto, int nivel, int maximo, Set<Object> visitados, StringBuilder sb) {
        List<Field> campos = new ArrayList<>();
        List<Class<?>> cadeia = new ArrayList<>();
        for(Class<?> c = objeto.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            cadeia.add(0, c);
        }
        for(Class<?> c : cadeia) {
            for(Field f : c.getDeclaredFields()) {
                if(!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic()) {
                    campos.add(f);
                }
            }
        }

        sb.append(objeto.getClass().getSimpleName()).append(" {");
        if(campos.isEmpty()) {
            sb.append("}");
            return;
        }
        sb.append('\n');
        for(Field f : campos) {
            sb.append(recuo(nivel + 1)).append(f.getName()).append(": ");
            try {
                f.setAccessible(true);
                descrever(f.get(objeto), nivel + 1, maximo, visitados, sb);
            } catch(RuntimeException | IllegalAccessException e) {
                sb.append("<inacessivel>");
            }
            sb.append('\n');
        }
        sb.append(recuo(nivel)).append("}");
    }

    private static void descreverColecao(Collection<?> colecao, int nivel, int maximo, Set<Object> visitados, StringBuilder sb) {
        sb.append(colecao.getClass().getSimpleName()).append(" [").append(colecao.size()).append("]");
        if(colecao.isEmpty()) {
            return;
        }
        sb.append(" {\n");
        int i = 0;
        for(Object item : colecao) {
            sb.append(recuo(nivel + 1)).append('[').append(i++).append("] ");
            descrever(item, nivel + 1, maximo, visitados, sb);
            sb.append('\n');
        }
        sb.append(recuo(nivel)).append("}");
    }

    private static void descreverMapa(Map<?, ?> mapa, int nivel, int maximo, Set<Object> visitados, StringBuilder sb) {
        sb.append(mapa.getClass().getSimpleName()).append(" [").append(mapa.size()).append("]");
        if(mapa.isEmpty()) {
            return;
        }
        sb.append(" {\n");
        for(Map.Entry<?, ?> e : mapa.entrySet()) {
            sb.append(recuo(nivel + 1));
            descrever(e.getKey(), nivel + 1, maximo, visitados, sb);
            sb.append(" => ");
            descrever(e.getValue(), nivel + 1, maximo, visitados, sb);
            sb.append('\n');
        }
        sb.append(recuo(nivel)).append("}");
    }

    private static void descreverArray(Object array, int nivel, int maximo, Set<Object> visitados, StringBuilder sb) {
        int tamanho = Array.getLength(array);
        sb.append(array.getClass().getComponentType().getSimpleName()).append("[").append(tamanho).append("]");
        if(tamanho == 0) {
            return;
        }
        sb.append(" {\n");
        for(int i = 0; i < tamanho; i++) {
            sb.append(recuo(nivel + 1)).append('[').append(i).append("] ");
            descrever(Array.get(array, i), nivel + 1, maximo, visitados, sb);
            sb.append('\n');
        }
        sb.append(recuo(nivel)).append("}");
    }

    private static String recuo(int nivel) {
        return "  ".repeat(nivel);
    }

    public static void main(String[] args) {
        String modo = args.length > 0 ? args[0] : "completo";

        switch(modo.toLowerCase()) {
            case "completo":
                System.out.println(relatorioCompleto());
                break;
            case "resumo":
                System.out.println(resumo());
                break;
            case "hierarquia":
                System.out.println(hierarquia());
                break;
            case "interfaces":
                System.out.println(interfaces());
                break;
            case "associacoes":
                System.out.println(associacoes());
                break;
            case "objeto":
                mostrarFazendaCarregada();
                break;
            default:
                Class<?> c = buscarClasse(modo);
                if(c == null) {
                    System.out.println("Classe nao encontrada no projeto: " + modo);
                    System.out.println("Opcoes: completo | resumo | hierarquia | interfaces | associacoes | objeto | <NomeDaClasse>");
                } else {
                    System.out.println(inspecionarClasse(c));
                }
        }
    }

    private static void mostrarFazendaCarregada() {
        Fazenda fazenda = new Fazenda(10000000.0);
        try {
            BancoDados.carregarOperacional(fazenda);
            BancoDados.carregarComercio(fazenda);
        } catch(FazendaException e) {
            System.out.println("Erro ao carregar os dados de exemplo: " + e.getMessage());
            return;
        }
        System.out.println(titulo("ESTADO INTERNO DE UMA FAZENDA CARREGADA"));
        System.out.println(inspecionarObjeto(fazenda));
    }
}