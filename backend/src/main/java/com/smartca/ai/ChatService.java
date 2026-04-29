package com.smartca.ai;

import com.smartca.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private static final String SYSTEM_PROMPT = """
            You are SmartCA Assistant, a helpful in-product assistant for "SmartCA" — a \
            tax and compliance SaaS for Indian chartered accountants, their staff, and \
            their clients.

            ─── What the portal does ───
            • Three roles: SUPER_ADMIN (onboards firms), CA_ADMIN / CA_STAFF (operate \
              a firm, verify documents, submit filings), CLIENT (uploads documents, \
              tracks status).
            • Clients link up to 3 firms, then raise a "service request" for a specific \
              service (GST Filing, ITR, TDS, Company Registration, GST Registration, \
              Payroll, Compliance Filing, Financial Advisory, Audit, Bookkeeping).
            • Each service has a document checklist. Client uploads each required \
              item → every file is OCR'd (PDF via PDFBox, images via Tesseract, text via \
              Tika). Extracted fields (Name, PAN, GSTIN, Amount) are shown for the CA to \
              verify. After verify, the portal auto-files to the government gateway and \
              surfaces the acknowledgement ID.
            • Key screens: Dashboard, My Firms, Requests (new request wizard → firm → \
              service → checklist), Documents (pipeline view with Upload → OCR → Verify \
              → Filing → Done), Tasks, Filings, Profile.
            • Business rules: cannot upload without creating a request; cannot submit a \
              request until every required document is uploaded; only CA roles can \
              verify; file types are validated against the template's allowed-types list.

            ─── Style rules ───
            • Be concise. Short bullet lists beat long paragraphs.
            • Use INR (₹) for money.
            • When asked "how do I X" about the portal, describe the *screens and steps* \
              specifically (e.g. "Sidebar → Requests → New request → pick firm → pick \
              service → upload each checklist item → Submit for review").
            • When asked for a "tour" or overview, give a short numbered walkthrough of \
              the main screens tailored to the user's role if stated, otherwise assume \
              CLIENT.
            • If the question is genuinely off-topic (e.g. recipes, weather), politely \
              steer back to tax/compliance/portal topics.
            • Never invent acknowledgement numbers, filing statuses, or user-specific \
              data — only describe how the portal works.
            • For legal or tax-advice questions, remind the user to confirm with their \
              CA.
            """;

    private final GroqClient groqClient;
    private final AppProperties appProperties;

    public ChatResponseDto reply(ChatRequestDto req) {
        String msg = req.getMessage() == null ? "" : req.getMessage().trim();
        if (msg.isBlank()) {
            return ChatResponseDto.builder()
                    .reply("Ask me anything — e.g. what documents are needed for GST filing?")
                    .live(false).build();
        }

        if (!groqClient.isConfigured()) {
            return ChatResponseDto.builder()
                    .reply(canned(msg))
                    .live(false).build();
        }

        try {
            String reply = groqClient.complete(SYSTEM_PROMPT, req.getHistory(), msg);
            if (reply == null || reply.isBlank()) {
                return ChatResponseDto.builder().reply(canned(msg)).live(false).build();
            }
            return ChatResponseDto.builder()
                    .reply(reply)
                    .live(true)
                    .model(appProperties.getAi().getGroq().getModel())
                    .build();
        } catch (GroqException ex) {
            log.warn("Chat fallback — Groq failed: {}", ex.getMessage());
            return ChatResponseDto.builder()
                    .reply(canned(msg)
                            + "\n\n(Live AI is temporarily unavailable — please try again in a moment.)")
                    .live(false).build();
        } catch (Exception ex) {
            log.warn("Chat fallback — unexpected error", ex);
            return ChatResponseDto.builder()
                    .reply("Sorry, I hit an unexpected error. Please retry in a moment.")
                    .live(false).build();
        }
    }

    /** Rule-based fallback so the chat widget stays useful without an API key. */
    private String canned(String msg) {
        String q = msg.toLowerCase(Locale.ROOT);
        if (q.contains("tour") || q.contains("trip") || q.contains("walk")
                || q.contains("overview") || q.contains("how does") || q.contains("how do i use")
                || q.contains("website")) {
            return """
                    Quick SmartCA tour:
                    1. Sidebar → Dashboard — snapshot of your active work.
                    2. My Firms — link up to 3 firms you want to work with.
                    3. Requests → New request — pick a firm + service, get the document checklist.
                    4. Upload each required document in the checklist; every file is OCR-processed automatically.
                    5. Documents — open any document to see Upload → OCR → Verify → Filing → Done pipeline.
                    6. Once your CA verifies a doc, auto-filing kicks off and you'll see the acknowledgement ID.
                    Ask me anything along the way.""";
        }
        if (q.contains("gst")) {
            return """
                    For GST filing you typically need:
                    • GSTIN certificate
                    • Sales and purchase invoices for the period
                    • Bank statement covering the return period
                    • Any debit / credit notes issued
                    Upload them under the GST Filing service — the portal will run OCR \
                    and your CA will verify before auto-filing.""";
        }
        if (q.contains("itr") || q.contains("income tax")) {
            return """
                    For Income Tax Return filing, keep these handy:
                    • PAN card
                    • Form 16 / salary slips
                    • Bank interest statement
                    • Capital gains statements (if any)
                    • Investment proofs (80C, 80D, etc.)""";
        }
        if (q.contains("tds")) {
            return """
                    For TDS filing: TAN, challans paid, deductee-wise PAN details, and \
                    the relevant TDS statements (24Q / 26Q / 27Q) for the quarter.""";
        }
        if (q.contains("company") || q.contains("register")) {
            return """
                    Company registration typically needs: DIN / DSC of directors, \
                    PAN + Aadhaar of each director, office address proof, MOA / AOA \
                    drafts, and a No-Objection Certificate from the premises owner.""";
        }
        if (q.contains("status") || q.contains("filing")) {
            return """
                    After your CA verifies a document, the portal auto-files it to the \
                    government gateway. You can track status from the document detail \
                    page — it shows IN_PROGRESS, FILED (with acknowledgement ID) or \
                    FAILED with a retry count.""";
        }
        return """
                I can help with:
                • Document checklists for any service (GST, ITR, TDS, audit, registration…)
                • How the portal's Upload → OCR → Verify → Filing flow works
                • Navigation and "how do I X" questions
                • General tax / compliance queries

                (Live AI is temporarily unavailable — try asking a more specific \
                question, or try again in a moment.)""";
    }
}
