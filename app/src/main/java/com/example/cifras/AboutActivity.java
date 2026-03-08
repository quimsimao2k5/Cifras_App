package com.example.cifras;

import android.os.Bundle;
import android.text.Layout;
import android.text.Spannable;
import android.text.method.LinkMovementMethod;
import android.text.style.BackgroundColorSpan;
import android.text.style.URLSpan;
import android.view.MotionEvent;
import android.widget.ScrollView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.widget.TextView;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import androidx.core.graphics.ColorUtils;
import com.google.android.material.color.MaterialColors;
import io.noties.markwon.Markwon;
import io.noties.markwon.ext.tables.TablePlugin;

public class AboutActivity extends AppCompatActivity {

    private final Map<String, Integer> anchorOffsets = new HashMap<>();
    private final Map<String, HeadingAnchor> anchorsById = new HashMap<>();
    private ScrollView aboutScroll;
    private TextView aboutText;
    private Object activeHighlightSpan;
    private Runnable clearHighlightRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        aboutScroll = findViewById(R.id.about_scroll);
        aboutText = findViewById(R.id.about_text);

        // Carregar o markdown
        String markdownText = loadMarkdownFromRaw(R.raw.about);
        List<HeadingAnchor> headingAnchors = extractHeadingAnchors(markdownText);
        for (HeadingAnchor headingAnchor : headingAnchors) {
            anchorsById.put(headingAnchor.id, headingAnchor);
        }

        // Configurar Markwon com suporte a tabelas
        Markwon markwon = Markwon.builder(this)
                .usePlugin(TablePlugin.create(this))
                .build();

        markwon.setMarkdown(aboutText, markdownText);
        aboutText.setMovementMethod(new AnchorMovementMethod(this::scrollToAnchor));
        aboutText.post(() -> buildAnchorOffsets(headingAnchors));
    }

    private String loadMarkdownFromRaw(int resourceId) {
        try (InputStream is = getResources().openRawResource(resourceId);
             InputStreamReader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
            StringBuilder builder = new StringBuilder();
            char[] buffer = new char[1024];
            int charsRead;
            while ((charsRead = reader.read(buffer)) != -1) {
                builder.append(buffer, 0, charsRead);
            }
            return builder.toString();
        } catch (IOException e) {
            return "Erro ao carregar conteúdo.";
        }
    }

    private List<HeadingAnchor> extractHeadingAnchors(String markdownText) {
        List<HeadingAnchor> headings = new ArrayList<>();
        Pattern pattern = Pattern.compile("^(#{1,6})\\s+(.+?)\\s*$", Pattern.MULTILINE);
        Matcher matcher = pattern.matcher(markdownText);

        while (matcher.find()) {
            String rawTitle = matcher.group(2);
            if (rawTitle == null) {
                continue;
            }
            String title = rawTitle.trim();
            headings.add(new HeadingAnchor(normalizeAnchor(title), title));
        }

        return headings;
    }

    private void buildAnchorOffsets(List<HeadingAnchor> headings) {
        anchorOffsets.clear();
        CharSequence renderedText = aboutText.getText();
        if (renderedText == null) {
            return;
        }

        String fullText = renderedText.toString();
        int searchStart = 0;

        for (HeadingAnchor heading : headings) {
            int index = fullText.indexOf(heading.title, searchStart);
            if (index >= 0) {
                heading.offset = index;
                anchorOffsets.put(heading.id, index);
                searchStart = index + heading.title.length();
            }
        }
    }

    private void scrollToAnchor(String anchor) {
        String normalizedAnchor = normalizeAnchor(anchor);
        HeadingAnchor heading = anchorsById.get(normalizedAnchor);
        Integer offset = anchorOffsets.get(normalizedAnchor);
        Layout layout = aboutText.getLayout();
        if (heading == null || offset == null || layout == null) {
            return;
        }

        int line = layout.getLineForOffset(offset);
        int y = aboutText.getTop() + layout.getLineTop(line);
        aboutScroll.smoothScrollTo(0, Math.max(y, 0));
        aboutText.postDelayed(() -> highlightAnchor(heading), 120);
    }

    private void highlightAnchor(HeadingAnchor heading) {
        CharSequence text = aboutText.getText();
        if (!(text instanceof Spannable spannable) || heading.offset < 0) {
            return;
        }

        clearActiveHighlight(spannable);

        int start = heading.offset;
        int end = Math.min(start + heading.title.length(), spannable.length());
        if (start >= end) {
            return;
        }

        int baseColor = MaterialColors.getColor(aboutText, com.google.android.material.R.attr.colorSecondary, 0xFF42A5F5);
        BackgroundColorSpan highlightSpan = new BackgroundColorSpan(ColorUtils.setAlphaComponent(baseColor, 70));
        spannable.setSpan(highlightSpan, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        activeHighlightSpan = highlightSpan;
        aboutText.invalidate();

        if (clearHighlightRunnable != null) {
            aboutText.removeCallbacks(clearHighlightRunnable);
        }
        clearHighlightRunnable = () -> clearActiveHighlight((Spannable) aboutText.getText());
        aboutText.postDelayed(clearHighlightRunnable, 1500);
    }

    private void clearActiveHighlight(Spannable spannable) {
        if (activeHighlightSpan != null) {
            spannable.removeSpan(activeHighlightSpan);
            activeHighlightSpan = null;
            aboutText.invalidate();
        }
    }

    private String normalizeAnchor(String text) {
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");

        return normalized.startsWith("#") ? normalized.substring(1) : normalized;
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private static class HeadingAnchor {
        final String id;
        final String title;
        int offset = -1;

        HeadingAnchor(String id, String title) {
            this.id = id;
            this.title = title;
        }
    }

    private static class AnchorMovementMethod extends LinkMovementMethod {
        private final AnchorClickListener listener;

        AnchorMovementMethod(AnchorClickListener listener) {
            this.listener = listener;
        }

        @Override
        public boolean onTouchEvent(TextView widget, Spannable buffer, MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                int x = (int) event.getX();
                int y = (int) event.getY();

                x -= widget.getTotalPaddingLeft();
                y -= widget.getTotalPaddingTop();
                x += widget.getScrollX();
                y += widget.getScrollY();

                Layout layout = widget.getLayout();
                if (layout != null) {
                    int line = layout.getLineForVertical(y);
                    int off = layout.getOffsetForHorizontal(line, x);
                    URLSpan[] spans = buffer.getSpans(off, off, URLSpan.class);

                    if (spans.length > 0) {
                        URLSpan span = spans[0];
                        int start = buffer.getSpanStart(span);
                        int end = buffer.getSpanEnd(span);
                        if (off >= start && off <= end) {
                            String url = span.getURL();
                            if (url != null && url.startsWith("#")) {
                                listener.onAnchorClick(url.substring(1));
                                return true;
                            }
                        }
                    }
                }
            }

            return super.onTouchEvent(widget, buffer, event);
        }
    }

    private interface AnchorClickListener {
        void onAnchorClick(String anchor);
    }
}