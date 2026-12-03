package com.hiltonroscoe.gufo.ttml2;

import com.hiltonroscoe.gufo.harness.eventb.CamilleProject;
import com.hiltonroscoe.gufo.harness.eventb.EventBText;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Clause 8.1.1 is the transition. An omitted xml:space on the tt element
 * is treated as default. Camille text is the source. The test generates
 * the Rodin save, checks it against the coverage rows, and walks the
 * concrete states. The prune and the time arithmetic are the sentences
 * the checker rejects.
 */
class EventBBehaviorTest {

    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final String VOCABULARY = "https://hiltonroscoe.com/ns/gufo/eventb-coverage#";
    private static final String PRUNE =
            "children \u2254 {c\u21a6child(c)\u2223c\u2208dom(children)\u2227kept(c)}";
    private static final String CLOCK =
            "C \u2254 3600*hours+60*minutes+seconds+fraction";
    private static final String ZERO = "hours \u2254 0";
    private static final String TICKS = "C \u2254 ticks/tickRate";
    private static final String EPOCH = "epochOffset \u2254 localMidnight-epochBegin";
    private static final String CLOCK_REAL = "R \u2254 C+epochOffset+discontinuityOffset";
    private static final String MEDIA =
            "M \u2254 referenceBegin+3600*hours+60*minutes+seconds"
                    + "+((frames+(subFrames/subFrameRate))/effectiveFrameRate)";
    private static final String MEDIA_TICKS = "M \u2254 referenceBegin+ticks/tickRate";
    private static final String MEDIA_REAL = "R \u2254 playRate*M+epochOffset";
    private static final String SMPTE =
            "S \u2254 (countedFrames-droppedFrames+(subFrames/subFrameRate))/effectiveFrameRate";
    private static final String COUNTED =
            "countedFrames \u2254 (3600*hours+60*minutes+seconds)*frameRate+frames";
    private static final String DROP_NTSC =
            "droppedFrames \u2254 (hours*54+minutes-floor(minutes/10))*2";
    private static final String DROP_PAL =
            "droppedFrames \u2254 (hours*27+floor(minutes/2)-floor(minutes/20))*4";
    private static final String DROP_ZERO = "droppedFrames \u2254 0";

    private static Path project;

    @BeforeAll
    static void translateCamille() throws Exception {
        project = CamilleProject.generate(ROOT.resolve("eventb/xml-space-default"));
    }

    @Test
    void reasonedModulesDoNotImportTheEventBVocabulary() throws Exception {
        List<Path> files = new ArrayList<>();
        try (var ontology = Files.list(ROOT.resolve("ontology"))) {
            ontology.filter(path -> path.toString().endsWith(".ttl")).forEach(files::add);
        }
        try (var questions = Files.list(ROOT.resolve("cq"))) {
            questions.filter(path -> path.toString().endsWith(".ttl")).forEach(files::add);
        }
        for (Path file : files) {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            assertFalse(text.contains(VOCABULARY), file + " names the Event-B coverage vocabulary");
            assertFalse(text.contains("eventb/"), file + " points at the Event-B directory");
        }
    }

    @Test
    void omittedXmlSpaceBecomesDefault() throws Exception {
        String registry = registry();
        assertDoesNotImportTheDomain(registry);
        assertTrue(registry.contains("event: "));
        Set<String> ids = EventBText.check(project, registry, "ttml2:EventB-");
        for (String id : List.of(
                "ttml2:EventB-consider",
                "ttml2:EventB-consider-flag",
                "ttml2:EventB-prune",
                "ttml2:EventB-3_1-instance",
                "ttml2:EventB-3_2_2-semantics",
                "ttml2:EventB-3_2_3-result",
                "ttml2:EventB-4_1-type",
                "ttml2:EventB-4_2-type",
                "ttml2:EventB-4_3-type",
                "ttml2:EventB-5_1-namespaces",
                "ttml2:EventB-8_1_1-root",
                "ttml2:EventB-12_3_1-forms",
                "ttml2:EventB-12_4-duration",
                "ttml2:EventB-A-encodings",
                "ttml2:EventB-B_2-shape",
                "ttml2:EventB-I_1-clock",
                "ttml2:EventB-I_2-media",
                "ttml2:EventB-I_3-smpte")) {
            assertTrue(ids.contains(id), id);
        }
        List<String> variables = List.of("space", "defaulted");
        Set<String> seen = walk(
                project.resolve("XmlSpaceDefault_flag.bum"),
                variables,
                state -> "default".equals(state.get("space")) == "TRUE".equals(state.get("defaulted")));
        assertEquals(Set.of("absent,FALSE", "default,TRUE"), seen);
        Map<String, EventSpec> events = events(project.resolve("XmlSpaceDefault_flag.bum"));
        assertTrue(events.get("consider").guards.contains("space=absent"));
        assertTrue(events.get("consider").actions.contains("space \u2254 default"));
        assertTrue(events.get("consider").actions.contains("defaulted \u2254 TRUE"));
        assertEquals("consider", events.get("consider").refines);
        Map<String, String> defaulted = Map.of("space", "default", "defaulted", "TRUE");
        assertFalse(enabled(events.get("consider"), defaulted, variables));
        String camille = camilleText();
        assertFalse(camille.contains("\u2223"), "a comprehension is not weakened into Camille");
        assertFalse(camille.contains("3600"), "clock arithmetic is not weakened into Camille");
        assertFalse(camille.contains("tickRate"), "tick division is not weakened into Camille");
        assertFalse(camille.contains("pruned"), "the prune is not a phase");
        assertRejected(registry, PRUNE);
        assertRejected(registry, CLOCK);
        assertRejected(registry, ZERO);
        assertRejected(registry, TICKS);
        assertRejected(registry, EPOCH);
        assertRejected(registry, CLOCK_REAL);
        assertRejected(registry, MEDIA);
        assertRejected(registry, MEDIA_TICKS);
        assertRejected(registry, MEDIA_REAL);
        assertRejected(registry, SMPTE);
        assertRejected(registry, COUNTED);
        assertRejected(registry, DROP_NTSC);
        assertRejected(registry, DROP_PAL);
        assertRejected(registry, DROP_ZERO);
    }

    private static void assertRejected(String registry, String formula) {
        IllegalArgumentException rejected = assertThrows(
                IllegalArgumentException.class, () -> EventBText.parseAssignment(formula));
        assertTrue(registry.contains(rejected.getMessage()), rejected.getMessage());
    }

    private static String camilleText() throws Exception {
        StringBuilder text = new StringBuilder();
        try (var paths = Files.list(ROOT.resolve("eventb/xml-space-default"))) {
            for (Path path : paths.toList()) {
                if (path.toString().endsWith(".camille")) {
                    text.append(Files.readString(path, StandardCharsets.UTF_8));
                }
            }
        }
        return text.toString();
    }

    private static String registry() throws Exception {
        return Files.readString(ROOT.resolve("eventb/xml-space-coverage.ttl"), StandardCharsets.UTF_8);
    }

    private static void assertDoesNotImportTheDomain(String registry) {
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/ttml2#"));
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/ttml2>"));
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/markup#"));
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xml#"));
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xmlns#"));
        assertFalse(registry.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xsddt#"));
        assertFalse(registry.contains("owl:imports <http://purl.org/nemo/gufo#>"));
    }

    private static Set<String> walk(Path machine, List<String> variables, java.util.function.Predicate<Map<String, String>> glue)
            throws Exception {
        Map<String, EventSpec> specs = events(machine);
        Map<String, String> start = apply(new LinkedHashMap<>(), specs.get("INITIALISATION").actions);
        Set<String> seen = new LinkedHashSet<>();
        ArrayDeque<Map<String, String>> pending = new ArrayDeque<>();
        pending.add(start);
        while (!pending.isEmpty()) {
            Map<String, String> state = pending.remove();
            String key = key(variables, state);
            if (!seen.add(key)) {
                continue;
            }
            assertTrue(glue.test(state), key);
            for (EventSpec event : specs.values()) {
                if (event.label.equals("INITIALISATION") || !enabled(event, state, variables)) {
                    continue;
                }
                pending.add(apply(state, event.actions));
            }
        }
        return seen;
    }

    private static boolean enabled(EventSpec event, Map<String, String> state, List<String> variables) {
        for (String guard : event.guards) {
            if (guard.contains("\u2208") || !guard.contains("=")) {
                continue;
            }
            int eq = guard.indexOf('=');
            String left = guard.substring(0, eq);
            String right = guard.substring(eq + 1);
            if (!variables.contains(left)) {
                continue;
            }
            if (!right.equals(state.get(left))) {
                return false;
            }
        }
        return true;
    }

    private static Map<String, String> apply(Map<String, String> state, List<String> actions) {
        Map<String, String> next = new LinkedHashMap<>(state);
        for (String action : actions) {
            if (action.contains(":\u2208")) {
                throw new AssertionError("concrete action is nondeterministic: " + action);
            }
            int becomes = action.indexOf(" \u2254 ");
            if (becomes < 0) {
                throw new AssertionError("unparsed action " + action);
            }
            next.put(action.substring(0, becomes), action.substring(becomes + " \u2254 ".length()));
        }
        return next;
    }

    private static String key(List<String> variables, Map<String, String> state) {
        return variables.stream().map(state::get).collect(Collectors.joining(","));
    }

    private static Map<String, EventSpec> events(Path file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        Document document = factory.newDocumentBuilder().parse(file.toFile());
        Map<String, EventSpec> specs = new LinkedHashMap<>();
        collect(document.getDocumentElement(), specs);
        return specs;
    }

    private static void collect(Element element, Map<String, EventSpec> specs) {
        if (element.getTagName().endsWith(".event")) {
            String label = element.getAttribute("org.eventb.core.label");
            specs.put(label, eventSpec(label, element));
        }
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element nested) {
                collect(nested, specs);
            }
        }
    }

    private static EventSpec eventSpec(String label, Element event) {
        List<String> guards = new ArrayList<>();
        List<String> actions = new ArrayList<>();
        String refines = "";
        NodeList children = event.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (!(child instanceof Element nested)) {
                continue;
            }
            if (nested.getTagName().endsWith(".guard")) {
                guards.add(nested.getAttribute("org.eventb.core.predicate"));
            } else if (nested.getTagName().endsWith(".action")) {
                actions.add(nested.getAttribute("org.eventb.core.assignment"));
            } else if (nested.getTagName().endsWith(".refinesEvent")) {
                refines = nested.getAttribute("org.eventb.core.target");
            }
        }
        return new EventSpec(label, guards, actions, refines);
    }

    private record EventSpec(String label, List<String> guards, List<String> actions, String refines) {
    }
}
