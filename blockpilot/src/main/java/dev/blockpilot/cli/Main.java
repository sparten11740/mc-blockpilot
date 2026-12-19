package dev.blockpilot.cli;

import dev.blockpilot.wire.LineProtocol;
import java.io.BufferedReader;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

/** The command-line client; it runs on a bare JVM with nothing but the jar, through the launcher the game writes. */
public final class Main {
    /** Windows editors and PowerShell may start a UTF-8 file with it. */
    private static final String BYTE_ORDER_MARK = "\uFEFF";

    private Main() {
    }

    public static void main(String[] args) {
        PrintStream out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(new FileOutputStream(FileDescriptor.err), true, StandardCharsets.UTF_8);
        System.exit(run(args, System.in, out, err));
    }

    static int run(String[] args, PrintStream out, PrintStream err) {
        return run(args, InputStream.nullInputStream(), out, err);
    }

    static int run(String[] args, InputStream in, PrintStream out, PrintStream err) {
        Options options;
        try {
            options = Options.parse(args);
        } catch (IllegalArgumentException e) {
            err.println("blockpilot: " + e.getMessage() + "; see --help");
            return 2;
        }
        if (options.help()) {
            out.print(Options.USAGE);
            return 0;
        }
        try {
            if (options.mcp()) {
                String version = System.getProperty(Launcher.VERSION_PROPERTY, "unknown");
                BufferedReader lines = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                return new StdioServer(lines, out, new GameRelay(options.gameDir(), version, err), version).run();
            }
            return new ShellClient(options, scriptLine(options, in), out, err).run();
        } catch (SocketTimeoutException e) {
            err.println("blockpilot: timed out");
            return 2;
        } catch (IOException | IllegalArgumentException e) {
            err.println("blockpilot: " + e.getMessage());
            return 2;
        }
    }

    /** The script as one request line. The blank keeps a backslash at a line's end from escaping the semicolon. */
    private static String scriptLine(Options options, InputStream in) throws IOException {
        String script = options.scriptFile() == null ? options.script() : read(options.scriptFile(), in);
        String line = script.replace("\r\n", "\n").replace("\n", " ;");
        if (line.getBytes(StandardCharsets.UTF_8).length > LineProtocol.MAX_LINE) {
            throw tooLong();
        }
        return line;
    }

    private static String read(Path file, InputStream in) throws IOException {
        boolean stdin = file.equals(Options.STDIN);
        String source = stdin ? "standard input" : file.toString();
        int longest = LineProtocol.MAX_LINE + BYTE_ORDER_MARK.getBytes(StandardCharsets.UTF_8).length;
        byte[] bytes;
        try (InputStream script = stdin ? in : Files.newInputStream(file)) {
            bytes = script.readNBytes(longest + 1);
        } catch (NoSuchFileException e) {
            throw new IOException("no script file " + source, e);
        } catch (AccessDeniedException e) {
            // Windows also answers this for a folder.
            throw new IOException("can't read the script from " + source + ": access denied, or not a file", e);
        } catch (IOException e) {
            throw new IOException("can't read the script from " + source + ": " + e.getMessage(), e);
        }
        if (bytes.length > longest) {
            throw tooLong();
        }
        try {
            String text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
            return text.startsWith(BYTE_ORDER_MARK) ? text.substring(1) : text;
        } catch (CharacterCodingException e) {
            throw new IOException("the script in " + source + " isn't UTF-8 text", e);
        }
    }

    private static IOException tooLong() {
        return new IOException("the script is longer than the " + LineProtocol.MAX_LINE
            + " bytes the game reads, where a line break counts as 2; split it");
    }
}
