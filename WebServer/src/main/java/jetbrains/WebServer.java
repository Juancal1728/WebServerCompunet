package jetbrains;

import java.net.*;

public class WebServer {

    public static void main(String argv[]) throws Exception {

        // Puerto configurable por argumento de línea de comandos (por defecto 9010).
        int port = 9010;
        if (argv.length > 0) {
            try {
                port = Integer.parseInt(argv[0]);
            } catch (NumberFormatException e) {
                System.out.println("Puerto inválido: " + argv[0] + ". Usando puerto por defecto " + port);
            }
        }

        if (port <= 1024) {
            System.out.println("Advertencia: El puerto debe ser mayor a 1024. Se recibió: " + port);
            System.out.println("Usando puerto por defecto: 9010");
            port = 9010;
        }

        ServerSocket listenSocket = new ServerSocket(port);

        System.out.println("Servidor Web activo en puerto " + port);
        System.out.println("Acceda a http://localhost:" + port + "/index.html");

        while (true) {
            // Escucha por una solicitud de conexión TCP.
            Socket connectionSocket = listenSocket.accept();

            // Construye un objeto para procesar el mensaje de solicitud HTTP.
            HttpRequest request = new HttpRequest(connectionSocket);

            // Crea un nuevo hilo para procesar la solicitud.
            Thread thread = new Thread(request);

            // Inicia el hilo.
            thread.start();
        }
    }
}
