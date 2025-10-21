import com.sun.tools.attach.AgentInitializationException;
import com.sun.tools.attach.AgentLoadException;
import com.sun.tools.attach.AttachNotSupportedException;
import com.sun.tools.attach.VirtualMachine;

import java.io.IOException;

public class AttachClient {
    public static void main(String[] args) throws AgentLoadException, IOException, AgentInitializationException, AttachNotSupportedException {
        if (args.length == 0) {
            System.err.println("Использование: java AttachClient <PID>");
            return;
        }

        String pid = args[0];
        VirtualMachine vm = VirtualMachine.attach(pid);
        vm.loadAgent("./hotswap-agent/target/hotswap-agent-1.0.0.jar");
        vm.detach();

        System.out.println("Агент загружен в процесс " + pid);
    }
}
