package java.lang;

import java.io.IOException;

/**
 *
 */
class ProcessImpl {
    private ProcessImpl() {}
    native static Process start(String[] cmdarray, java.util.Map<String, String> environment, String dir,
                                boolean redirectErrorStream) throws IOException;

    /**
     * @vm-specific JNode: the OpenJDK 8 ProcessBuilder passes the redirect
     * table. The native implementation does not implement redirection yet,
     * so delegate to the classic start.
     */
    static Process start(String[] cmdarray, java.util.Map<String, String> environment, String dir,
                         ProcessBuilder.Redirect[] redirects, boolean redirectErrorStream)
        throws IOException {
        return start(cmdarray, environment, dir, redirectErrorStream);
    }
}
