package ejercicios_1_8.figuras.plugin;

import java.net.URL;
import java.net.URLClassLoader;
import java.util.HashMap;
import java.util.Map;

public class FiguraLoader extends URLClassLoader {
    private final Map<String, Class<?>> lds = new HashMap<>();

    public FiguraLoader(URL url,ClassLoader parent) {
        super(new URL[]{url}, parent);
    }

    @Override
    protected synchronized Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        if (lds.containsKey(name)) {
            return lds.get(name);
        }
        try {
            Class<?> clazz = findClass(name);
            if (resolve) {
                resolveClass(clazz);
            }
            lds.put(name, clazz);
            return clazz;
        } catch (ClassNotFoundException e) {
            return super.loadClass(name, resolve);
        }
    }

}
