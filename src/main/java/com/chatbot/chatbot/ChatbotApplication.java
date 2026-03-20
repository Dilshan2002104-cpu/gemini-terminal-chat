package com.chatbot.chatbot;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SpringBootApplication
public class ChatbotApplication {

    // ─── 256-Color Palette ──────────────────────────────────────────
    static final String RESET        = "\u001B[0m";
    static final String BOLD         = "\u001B[1m";
    static final String ITALIC       = "\u001B[3m";
    static final String UNDERLINE    = "\u001B[4m";

    static final String C_USER       = "\u001B[38;5;39m";   // Bright sky-blue
    static final String C_AI_LABEL   = "\u001B[38;5;83m";   // Bright lime-green
    static final String C_TEXT       = "\u001B[38;5;252m";  // Soft white
    static final String C_BOLD_TEXT  = "\u001B[38;5;222m";  // Gold
    static final String C_HEADER1    = "\u001B[38;5;213m";  // Pink-purple
    static final String C_HEADER2    = "\u001B[38;5;117m";  // Light blue
    static final String C_BOX       = "\u001B[38;5;242m";   // Dark grey
    static final String C_CODE_LANG  = "\u001B[38;5;208m";  // Orange
    static final String C_CODE_BODY  = "\u001B[38;5;230m";  // Cream
    static final String C_KW        = "\u001B[38;5;204m";   // Coral-red (keywords)
    static final String C_STRING    = "\u001B[38;5;114m";   // Muted green (strings)
    static final String C_COMMENT   = "\u001B[38;5;244m";   // Grey (comments)
    static final String C_BULLET    = "\u001B[38;5;81m";    // Cyan
    static final String C_FRAME     = "\u001B[38;5;99m";    // Purple (frame borders)
    static final String C_ERROR     = "\u001B[38;5;196m";   // Vivid red
    static final String C_THINKING  = "\u001B[38;5;246m";   // Mid grey
    static final String C_SEPARATOR = "\u001B[38;5;235m";   // Very dark grey

    // Code-block keywords
    static final String[] KEYWORDS = {
        "def", "class", "import", "from", "return", "if", "else", "elif",
        "for", "while", "print", "in", "not", "and", "or", "pass", "lambda",
        "public", "private", "protected", "static", "void", "new", "this",
        "int", "String", "boolean", "double", "float", "long", "null", "true", "false",
        "const", "let", "var", "function", "=>", "async", "await", "require", "export",
        "try", "catch", "finally", "throw", "throws", "extends", "implements"
    };

    public static void main(String[] args) {
        SpringApplication.run(ChatbotApplication.class, args);
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }

    @Bean
    public CommandLineRunner consoleChat(ChatClient chatClient) {
        return args -> {
            Scanner scanner = new Scanner(System.in);
            printHeader();

            while (true) {
                System.out.print("\n" + C_USER + BOLD + " ❯ You 👤 " + RESET + C_TEXT + " ");
                String userInput = scanner.nextLine().trim();

                if (userInput.equalsIgnoreCase("exit")) {
                    System.out.println("\n" + C_AI_LABEL + BOLD + " 🤖 Gemini: " + RESET + C_TEXT
                            + "Goodbye! Stay curious. ✨" + RESET);
                    break;
                }
                if (userInput.isBlank()) continue;

                // ── Thinking Indicator ─────────────────────────────────
                System.out.print("\n  " + C_THINKING + "⠿ Generating response..." + RESET + "\r");

                try {
                    // ── Buffer entire response + capture usage metadata ──
                    StringBuilder fullResponse = new StringBuilder();
                    final long[] tokenStats = {0, 0, 0}; // [promptTokens, completionTokens, totalTokens]

                    chatClient.prompt()
                            .user(userInput)
                            .stream()
                            .chatResponse()
                            .doOnNext(chatResponse -> {
                                // Accumulate content
                                if (chatResponse.getResult() != null
                                        && chatResponse.getResult().getOutput() != null
                                        && chatResponse.getResult().getOutput().getText() != null) {
                                    fullResponse.append(chatResponse.getResult().getOutput().getText());
                                }
                                // Capture token usage from the last chunk (non-null usage)
                                if (chatResponse.getMetadata() != null
                                        && chatResponse.getMetadata().getUsage() != null) {
                                    var usage = chatResponse.getMetadata().getUsage();
                                    if (usage.getPromptTokens() != null && usage.getPromptTokens() > 0) {
                                        tokenStats[0] = usage.getPromptTokens();
                                    }
                                    if (usage.getCompletionTokens() != null && usage.getCompletionTokens() > 0) {
                                        tokenStats[1] = usage.getCompletionTokens();
                                    }
                                    if (usage.getTotalTokens() != null && usage.getTotalTokens() > 0) {
                                        tokenStats[2] = usage.getTotalTokens();
                                    }
                                }
                            })
                            .blockLast();

                    // Clear the "Generating…" line
                    System.out.print("                              \r");

                    System.out.println("\n" + C_AI_LABEL + BOLD + " 🤖 GEMINI" + RESET);
                    renderMarkdown(fullResponse.toString());

                    // ── Token Usage Footer ─────────────────────────────
                    printTokenFooter(tokenStats[0], tokenStats[1], tokenStats[2]);

                } catch (Exception e) {
                    System.out.print("                              \r");
                    System.err.println("\n" + C_ERROR + BOLD + " ✖ Error: " + e.getMessage() + RESET);
                }
            }
            scanner.close();
            System.exit(0);
        };
    }

    // ─── Full Markdown Renderer ─────────────────────────────────────────────────
    private void renderMarkdown(String markdown) {
        // Split by code fences (```...```)
        Pattern fencePattern = Pattern.compile("```([a-zA-Z]*)(.*?)```", Pattern.DOTALL);
        Matcher matcher = fencePattern.matcher(markdown);

        int lastEnd = 0;
        while (matcher.find()) {
            // Render normal text before this code block
            String before = markdown.substring(lastEnd, matcher.start());
            renderTextSection(before);

            // Render code block
            String lang = matcher.group(1).trim();
            String code = matcher.group(2);
            // Remove leading newline from code
            if (code.startsWith("\n")) code = code.substring(1);
            if (code.endsWith("\n")) code = code.substring(0, code.length() - 1);
            renderCodeBlock(lang, code);

            lastEnd = matcher.end();
        }
        // Render any remaining text
        if (lastEnd < markdown.length()) {
            renderTextSection(markdown.substring(lastEnd));
        }
    }

    // ─── Render Normal Text ─────────────────────────────────────────────────────
    private void renderTextSection(String text) {
        if (text == null || text.isBlank()) return;
        String[] lines = text.split("\n");
        for (String line : lines) {
            printStyledLine(line);
        }
    }

    private void printStyledLine(String line) {
        // H1 header
        if (line.startsWith("### ")) {
            System.out.println(" " + C_HEADER2 + BOLD + UNDERLINE + line.substring(4) + RESET);
        } else if (line.startsWith("## ")) {
            System.out.println(" " + C_HEADER1 + BOLD + UNDERLINE + line.substring(3) + RESET);
        } else if (line.startsWith("# ")) {
            System.out.println("\n " + C_HEADER1 + BOLD + UNDERLINE + line.substring(2).toUpperCase() + RESET);
        }
        // Bullet / numbered list
        else if (line.matches("^(\\*|-|\\d+\\.) .*")) {
            String content = line.replaceFirst("^(\\*|-|\\d+\\.) ", "");
            System.out.println(" " + C_BULLET + "  ◦ " + RESET + C_TEXT + inlineStyle(content) + RESET);
        }
        // Sub-bullet
        else if (line.matches("^\\s{2,}(\\*|-) .*")) {
            String content = line.replaceFirst("^\\s+(\\*|-) ", "");
            System.out.println("     " + C_BOX + "• " + RESET + C_TEXT + inlineStyle(content) + RESET);
        }
        // Horizontal rule
        else if (line.matches("^(---+|===+)\\s*$")) {
            System.out.println(" " + C_BOX + "─".repeat(76) + RESET);
        }
        // Normal line
        else if (!line.isBlank()) {
            System.out.println(" " + C_TEXT + inlineStyle(line) + RESET);
        } else {
            System.out.println();
        }
    }

    // ─── Inline Styles (bold, italic, inline code, etc.) ───────────────────────
    private String inlineStyle(String text) {
        // Inline code: `code`
        text = text.replaceAll("`([^`]+)`", C_CODE_LANG + "$1" + RESET + C_TEXT);
        // Bold **text**
        text = text.replaceAll("\\*\\*([^*]+)\\*\\*", BOLD + C_BOLD_TEXT + "$1" + RESET + C_TEXT);
        // Italic *text*
        text = text.replaceAll("\\*([^*]+)\\*", ITALIC + "$1" + RESET + C_TEXT);
        return text;
    }

    // ─── Render Code Block ──────────────────────────────────────────────────────
    private void renderCodeBlock(String lang, String code) {
        String langLabel = lang.isEmpty() ? "code" : lang.toUpperCase();
        int boxWidth = 76;
        String topBar = "─".repeat(boxWidth - 2);

        System.out.println();
        System.out.println(" " + C_FRAME + "╭─" + C_CODE_LANG + BOLD + " 📝 " + langLabel + " " + RESET
                + C_FRAME + topBar.substring(Math.min(langLabel.length() + 5, topBar.length())) + "╮" + RESET);

        String[] codeLines = code.split("\n");
        for (String cl : codeLines) {
            String highlighted = syntaxHighlight(cl);
            System.out.println(" " + C_FRAME + "│ " + RESET + highlighted);
        }

        System.out.println(" " + C_FRAME + "╰" + "─".repeat(boxWidth) + "╯" + RESET);
        System.out.println();
    }

    // ─── Syntax Highlighter ─────────────────────────────────────────────────────
    private String syntaxHighlight(String line) {
        if (line == null) return "";

        // Comments
        if (line.stripLeading().startsWith("#") || line.stripLeading().startsWith("//")) {
            return C_COMMENT + ITALIC + line + RESET;
        }

        // Strings (double or single quoted)
        line = line.replaceAll("(\"[^\"]*\"|'[^']*')", C_STRING + "$1" + RESET + C_CODE_BODY);

        // Keywords (whole-word match using boundaries)
        for (String kw : KEYWORDS) {
            line = line.replaceAll("(?<![\\w.])" + Pattern.quote(kw) + "(?![\\w])",
                    C_KW + BOLD + kw + RESET + C_CODE_BODY);
        }

        return C_CODE_BODY + line + RESET;
    }

    // ─── Header Banner ──────────────────────────────────────────────────────────
    private void printHeader() {
        int width = 56; // inner width (between ║ and ║)
        String line1 = "🚀  GEMINI AI  •  ULTIMATE TERMINAL CHATBOT  🚀";
        String line2 = "Powered by Google Vertex AI  •  Spring AI";
        String line3 = "Type your question below. Type 'exit' to quit.";

        System.out.println();
        System.out.println(C_FRAME + "  ╔" + "═".repeat(width) + "╗" + RESET);
        System.out.println(C_FRAME + "  ║" + RESET + C_AI_LABEL + BOLD + centerPad(line1, width) + RESET + C_FRAME + "║" + RESET);
        System.out.println(C_FRAME + "  ║" + RESET + C_THINKING + centerPad(line2, width) + RESET + C_FRAME + "║" + RESET);
        System.out.println(C_FRAME + "  ║" + RESET + C_BOX + centerPad(line3, width) + RESET + C_FRAME + "║" + RESET);
        System.out.println(C_FRAME + "  ╚" + "═".repeat(width) + "╝" + RESET);
        System.out.println();
    }

    private void printTokenFooter(long promptTokens, long completionTokens, long totalTokens) {
        String sep = C_SEPARATOR + " │ " + RESET;
        String footer;
        if (totalTokens > 0) {
            footer = C_THINKING + " 📊 Tokens" + RESET
                    + sep + C_THINKING + "Prompt: " + RESET + C_BOLD_TEXT + BOLD + promptTokens + RESET
                    + sep + C_THINKING + "Response: " + RESET + C_BOLD_TEXT + BOLD + completionTokens + RESET
                    + sep + C_THINKING + "Total: " + RESET + C_AI_LABEL + BOLD + totalTokens + RESET;
        } else {
            footer = C_THINKING + " 📊 Token data not available for this response." + RESET;
        }
        System.out.println("\n" + C_SEPARATOR + "─".repeat(80) + RESET);
        System.out.println(footer);
        System.out.println(C_SEPARATOR + "─".repeat(80) + RESET);
    }

    private String centerPad(String text, int width) {
        // Strip ANSI codes for length calculation
        int visibleLen = text.replaceAll("\u001B\\[[;\\d]*m", "").length();
        int totalPad = width - visibleLen;
        int leftPad = totalPad / 2;
        int rightPad = totalPad - leftPad;
        return " ".repeat(Math.max(0, leftPad)) + text + " ".repeat(Math.max(0, rightPad));
    }
}
