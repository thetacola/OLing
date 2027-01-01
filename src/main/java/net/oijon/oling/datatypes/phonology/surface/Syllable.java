package net.oijon.oling.datatypes.phonology.surface;

import java.util.Objects;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import net.oijon.oling.datatypes.InvalidXMLException;
import net.oijon.oling.datatypes.phonology.Phonology;
import net.oijon.oling.info.Info;
import net.oijon.olog.Log;

public class Syllable {

	final static Log log = Info.log;
	
	private final SoundString onset;
	private final SoundString nucleus;
	private final SoundString coda;
	private final Phonology linkedPhono;

	// TODO: add various levels of stress

	private int nucleusWeight = 0;
	private int codaWeight = 0;

	public Syllable(SoundString onset, SoundString nucleus, SoundString coda, Phonology p) {
		this.onset = onset;
		this.nucleus = nucleus;
		this.coda = coda;
		linkedPhono = p;
	}
	
	public int getMoraicWeight() {
		return nucleusWeight + codaWeight;
	}

	public SoundString getOnset() {
		return onset;
	}

	public Syllable setOnset(SoundString onset) {
		return new Syllable(onset, this.nucleus, this.coda, this.linkedPhono);
	}

	public SoundString getNucleus() {
		return nucleus;
	}

	public Syllable setNucleus(SoundString nucleus) {
		return new Syllable(this.onset, nucleus, this.coda, this.linkedPhono);
	}

	public SoundString getCoda() {
		return coda;
	}

	public Syllable setCoda(SoundString coda) {
		return new Syllable(this.onset, this.nucleus, coda, this.linkedPhono);
	}
	
	public static Element toXML(Syllable s) throws ParserConfigurationException {
		DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Document doc = builder.newDocument();
        Element root = doc.createElement("syllable");
        
        if (s.onset != null) {
        	Element onset = doc.createElement("onset");
        	onset.appendChild(doc.importNode(SoundString.toXML(s.onset), true));
        	root.appendChild(onset);
        }
        if (s.nucleus != null) {
        	Element nucleus = doc.createElement("nucleus");
        	nucleus.appendChild(doc.importNode(SoundString.toXML(s.nucleus), true));
        	root.appendChild(nucleus);
        }
        if (s.coda != null) {
        	Element coda = doc.createElement("coda");
        	coda.appendChild(doc.importNode(SoundString.toXML(s.coda), true));
        	root.appendChild(coda);
        }
        return root;
	}
	
	public static Syllable fromXML(Element e, Phonology p) {
		SoundString onset = null;
		SoundString nucleus = null;
		SoundString coda = null;
		
		NodeList nl = e.getChildNodes();
		for (int i = 0; i < nl.getLength(); i++) {
			if (nl.item(i).getNodeType() == Node.ELEMENT_NODE) {
				Element child = (Element) nl.item(i);
				switch (child.getTagName()) {
					case "onset":
						onset = getFromChildTag(child.getChildNodes(), p);
						break;
					case "nucleus":
						nucleus = getFromChildTag(child.getChildNodes(), p);
						break;
					case "coda":
						coda = getFromChildTag(child.getChildNodes(), p);
						break;
					default:
						break;
				}
			}
		}
		
		return new Syllable(onset, nucleus, coda, p);
	}
	
	private static SoundString getFromChildTag(NodeList nl, Phonology p) {
		SoundString s = null;
		for (int i = 0; i < nl.getLength(); i++) {
			Node n = nl.item(i);
			if (n.getNodeType() == Node.ELEMENT_NODE) {
				Element e = (Element) n;
				if (e.getTagName().equals("soundstring")) {
					// at this point any error is from something up with the xml itself, and not whitespace or something
					try {
						s = SoundString.fromXML(e, p);
						break;
					} catch (InvalidXMLException e1) {
						log.err("Unable to parse portion of syllable! " + e1.toString());
					}
				}
			}
		}
		return s;
	}

	@Override
	public String toString() {
		String returnString = "";
		if (onset != null) {
			returnString += onset.toString();
		}
		if (nucleus != null) {
			returnString += nucleus.toString();
		}
		if (coda != null) {
			returnString += coda.toString();
		}
		return returnString;
	}
	
	@Override
	public boolean equals(Object o) {
		if (o instanceof Syllable) {
			Syllable s = (Syllable) o;
			return Objects.equals(onset, s.onset) && Objects.equals(nucleus, s.nucleus) && Objects.equals(coda, s.coda);
		}
		return false;
	}
	
	@Override
	public int hashCode() {
		return Objects.hash(onset, nucleus, coda);
	}
}
