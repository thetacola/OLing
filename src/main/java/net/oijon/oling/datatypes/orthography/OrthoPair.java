package net.oijon.oling.datatypes.orthography;

import net.oijon.oling.datatypes.InvalidXMLException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

public class OrthoPair implements Comparable<OrthoPair> {

	// Last edit: 12/16/25 ~n3
	
	private String phonemes;
	private String graphemes;
	
	/**
	 * Creates a correlation between a given set of phonemes and a given set of graphemes
	 * @param phonemes The phonemes of this pair
	 * @param graphemes The graphemes of this pair
	 */
	public OrthoPair(String phonemes, String graphemes) {
		this.phonemes = phonemes;
		this.graphemes = graphemes;
	}
	
	/**
	 * Gets the set of phonemes of this pair
	 * @return The phonemes in question
	 */
	public String getPhonemes() {
		return phonemes;
	}
	
	/**
	 * Gets the set of graphemes of this pair
	 * @return The graphemes in question
	 */
	public String getGraphemes() {
		return graphemes;
	}
	
	/**
	 * Sets the set of phonemes of this pair
	 * @param phonemes The new set of phonemes
	 */
	public void setPhonemes(String phonemes) {
		this.phonemes = phonemes;
	}
	
	/**
	 * Sets the set of graphemes of this pair
	 * @param graphemes The new set of graphemes
	 */
	public void setGraphemes(String graphemes) {
		this.graphemes = graphemes;
	}

	@Override
	public int compareTo(OrthoPair o) {
		return phonemes.compareTo(o.getPhonemes());
	}
	
	@Override
	public String toString() {
		return phonemes + ":" + graphemes;
	}
	
	@Override
	public boolean equals(Object o) {
		if (o instanceof OrthoPair) {
			OrthoPair op = (OrthoPair) o;
			if (op.getPhonemes().equals(phonemes) && op.getGraphemes().equals(graphemes)) {
				return true;
			}
		}
		return false;
	}

    public static Element toXML(OrthoPair op) throws ParserConfigurationException {
        DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Document doc = builder.newDocument();
        Element root = doc.createElement("pair");

        Element phonemes = doc.createElement("phonemes");
        phonemes.appendChild(doc.createTextNode(op.phonemes));
        root.appendChild(phonemes);

        Element graphemes = doc.createElement("graphemes");
        graphemes.appendChild(doc.createTextNode(op.graphemes));
        root.appendChild(graphemes);

        return root;
    }

    public static OrthoPair fromXML(Element e) throws InvalidXMLException {
    	OrthoPair op = new OrthoPair("", "");
        if (e.getTagName().equals("pair")) {
            NodeList nl = e.getChildNodes();
            for (int i = 0; i < nl.getLength(); i++) {
                switch (nl.item(i).getNodeName()) {
                    case "phonemes":
                        op.setPhonemes(nl.item(i).getTextContent());
                        break;
                    case "graphemes":
                        op.setGraphemes(nl.item(i).getTextContent());
                        break;
                    default:

                }
            }
            return op;
        } else {
            throw new InvalidXMLException("Node name not expected name! Expected: pair; Actual: " + e.getTagName());
        }
    }
}
