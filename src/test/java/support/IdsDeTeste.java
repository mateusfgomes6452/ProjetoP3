
package support;

import java.lang.reflect.Field;

public final class IdsDeTeste {

    private IdsDeTeste() {}

    public static void atribuir(Object entidade, Long id) {
        try {
            Field campo = entidade.getClass().getDeclaredField("id");
            campo.setAccessible(true);
            campo.set(entidade, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(
                    "Não foi possível atribuir o ID de teste.", e);
        }
    }
}