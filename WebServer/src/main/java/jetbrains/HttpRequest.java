package jetbrains;

import java.io.*;
import java.net.Socket;
import java.util.StringTokenizer;

public class HttpRequest implements Runnable {

    final static String CRLF = "\r\n";
    Socket socket;

    public HttpRequest(Socket socket) throws Exception {
        this.socket = socket;
    }

    // Implementa el método run() de la interface Runnable.
    public void run() {
        try {
            processRequest();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    private void processRequest() throws Exception {
        // Referencia al stream de salida del socket.
        DataOutputStream os = new DataOutputStream(socket.getOutputStream());

        // Referencia y filtros (InputStreamReader y BufferedReader) para el stream de
        // entrada.
        BufferedReader br = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

        // Recoge la línea de solicitud HTTP del mensaje.
        String requestLine = br.readLine();

        if (requestLine == null || requestLine.isEmpty()) {
            os.close();
            br.close();
            socket.close();
            return;
        }

        // Muestra la línea de solicitud en la pantalla.
        System.out.println();
        System.out.println("--- Nueva solicitud ---");
        System.out.println("Línea de solicitud: " + requestLine);

        // Recoge y muestra las líneas de header.
        System.out.println("Headers:");
        String headerLine = null;
        while ((headerLine = br.readLine()) != null && headerLine.length() != 0) {
            System.out.println("  " + headerLine);
        }
        System.out.println("--- Fin de headers ---");

        // Extrae el nombre del archivo de la línea de solicitud.
        StringTokenizer lineParts = new StringTokenizer(requestLine);
        String method = lineParts.nextToken(); // Método HTTP (se asume GET).
        String fileName = lineParts.nextToken();

        // Si se solicita "/", servir index.html por defecto.
        if (fileName.equals("/")) {
            fileName = "/index.html";
        }

        // Anexa "src/main/resources" para indicar el directorio de recursos.
        fileName = "src/main/resources" + fileName;

        // Abre el archivo seleccionado.
        FileInputStream fis = null;
        boolean fileExists = true;
        try {
            fis = new FileInputStream(fileName);
        } catch (FileNotFoundException e) {
            fileExists = false;
        }

        // Construye el mensaje de respuesta.
        String statusLine = null;
        String contentTypeLine = null;

        if (fileExists) {
            statusLine = "HTTP/1.0 200 OK" + CRLF;
            contentTypeLine = "Content-type: " + contentType(fileName) + CRLF;
        } else {
            statusLine = "HTTP/1.0 404 Not Found" + CRLF;
            contentTypeLine = "Content-type: text/html" + CRLF;
        }

        // Envía la línea de estado.
        os.writeBytes(statusLine);

        // Envía el contenido de la línea content-type.
        os.writeBytes(contentTypeLine);

        // Envía una línea en blanco para indicar el final de las líneas de header.
        os.writeBytes(CRLF);

        // Envía el cuerpo del mensaje.
        if (fileExists) {
            sendBytes(fis, os);
            fis.close();
        } else {
            // Intenta servir el archivo 404.html personalizado.
            FileInputStream fis404 = null;
            try {
                fis404 = new FileInputStream("src/main/resources/404.html");
                sendBytes(fis404, os);
                fis404.close();
            } catch (FileNotFoundException e) {
                // Si no existe 404.html, envía un mensaje de error por defecto.
                String entityBody = "<HTML>" +
                        "<HEAD><TITLE>404 Not Found</TITLE></HEAD>" +
                        "<BODY><h1>404 - Recurso no encontrado</h1>" +
                        "<p>El archivo solicitado no existe en el servidor.</p></BODY></HTML>";
                os.writeBytes(entityBody);
            }
        }

        // Cierra los streams y el socket.
        os.close();
        br.close();
        socket.close();
    }

    private static void sendBytes(FileInputStream fis, OutputStream os) throws Exception {
        // Construye un buffer de 1KB para guardar los bytes cuando van hacia el socket.
        byte[] buffer = new byte[1024];
        int bytes = 0;

        // Copia el archivo solicitado hacia el output stream del socket.
        while ((bytes = fis.read(buffer)) != -1) {
            os.write(buffer, 0, bytes);
        }
    }

    private static String contentType(String fileName) {
        if (fileName.endsWith(".htm") || fileName.endsWith(".html")) {
            return "text/html";
        }
        if (fileName.endsWith(".gif")) {
            return "image/gif";
        }
        if (fileName.endsWith(".jpeg") || fileName.endsWith(".jpg")) {
            return "image/jpeg";
        }
        return "application/octet-stream";
    }
}
