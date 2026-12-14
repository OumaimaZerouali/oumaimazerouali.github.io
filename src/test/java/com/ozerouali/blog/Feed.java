package com.ozerouali.blog;

import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.IntStream;

final class Feed {

    private Feed() {
    }

    static List<Element> items(Path file) throws Exception {
        var nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(file.toFile())
                .getElementsByTagName("item");
        return IntStream.range(0, nodes.getLength()).mapToObj(index -> (Element) nodes.item(index)).toList();
    }

    static String text(Element item, String name) {
        return item.getElementsByTagName(name).item(0).getTextContent().strip();
    }
}
