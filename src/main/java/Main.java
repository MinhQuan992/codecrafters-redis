void main() {
    // You can use print statements as follows for debugging, they'll be visible when running tests.
    IO.println("Logs from your program will appear here!");

    //  Uncomment the code below to pass the first stage
    ServerSocket serverSocket;
    Socket clientSocket = null;
    int port = 6379;
    try {
        serverSocket = new ServerSocket(port);
        // Since the tester restarts your program quite often, setting SO_REUSEADDR
        // ensures that we don't run into 'Address already in use' errors
        serverSocket.setReuseAddress(true);
        // Wait for connection from client.
        clientSocket = serverSocket.accept();
        InputStream inputStream = clientSocket.getInputStream();
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            clientSocket.getOutputStream().write("+PONG\r\n".getBytes());
        }
    } catch (IOException e) {
        IO.println("IOException: " + e.getMessage());
    } finally {
        try {
            if (clientSocket != null) {
                clientSocket.close();
            }
        } catch (IOException e) {
            IO.println("IOException: " + e.getMessage());
        }
    }
}
