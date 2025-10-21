import net.bytebuddy.ByteBuddy;
import net.bytebuddy.dynamic.DynamicType;
import net.bytebuddy.dynamic.scaffold.MethodGraph;
import net.bytebuddy.implementation.FixedValue;
import net.bytebuddy.matcher.ElementMatchers;

import java.lang.instrument.ClassDefinition;
import java.lang.instrument.Instrumentation;

public class HotSwapAgent {
    public static void agentmain(String args, Instrumentation inst) {
        System.out.println("HotSwapAgent started");
        try {
            Class<?> messageServiceClass = null;
            for (Class<?> clazz : inst.getAllLoadedClasses()) {
                if ("MessageService".equals(clazz.getSimpleName())) {
                    messageServiceClass = clazz;
                    break;
                }
            }

            if (messageServiceClass == null) {
                System.err.println("Класс MessageService не найден.");
                return;
            }

            // Проверяем, что класс можно переопределять
            if (!inst.isModifiableClass(messageServiceClass)) {
                System.err.println("Класс MessageService не поддерживает redefine.");
                return;
            }

            // Генерируем новый байткод
            DynamicType.Unloaded<?> unloaded = new ByteBuddy()
                    .with(MethodGraph.Compiler.DEFAULT)
                    .redefine(messageServiceClass)
                    .method(ElementMatchers.named("getMessage"))
                    .intercept(FixedValue.value("Hello from HotSwapAgent!"))
                    .make();

            // Выполняем redefine через Instrumentation
            inst.redefineClasses(new ClassDefinition(messageServiceClass, unloaded.getBytes()));

            System.out.println("MessageService.getMessage() успешно изменён!");
        } catch (Exception e) {
            System.err.println("Ошибка в HotSwapAgent:");
            e.printStackTrace();
        }
    }
}
