package net.oijon.oling.datatypes.lexicon.morpheme;

import java.util.ArrayList;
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
import net.oijon.oling.datatypes.phonology.surface.SyllableString;
import net.oijon.oling.osca.Rule;

public class Morpheme {

	/**
	 * One must be very careful when editing this class. It should be immutable, however this cannot have final fields,
	 * as the XML parser requires editing outside of a constructor. This is not ideal, but making sure that errors only appear
	 * in the XML methods when 'final' is added should do the trick.
	 */
	
	/**
	 * Morphemes should theoretically only represent the elemental parts of a given word that cannot be broken down further, but
	 * this makes it far easier to represent as a tree
	 */
	
	private final SyllableString sounds;
	private final String meaning;
	private final MorphemeType mt;
	private final Morpheme left;
	private final Morpheme right;
	//private final ArrayList<Rule> comboRuleset = new ArrayList<>();
	
	public Morpheme(SyllableString sounds, String meaning, MorphemeType mt) {
		this.sounds = sounds;
		this.meaning = meaning;
		this.mt = mt;
		this.left = null;
		this.right = null;
	}
	
	public Morpheme(SyllableString sounds, String meaning, MorphemeType mt, Morpheme left, Morpheme right) {
		this.sounds = sounds;
		this.meaning = meaning;
		this.mt = mt;
		ArrayList<Morpheme> checked = new ArrayList<>();
		checked.add(this);
		if (!checkForLoops(left, checked)) {
			this.left = left;
		} else {
			this.left = null;
		}
		checked.clear();
		checked.add(this);
		if (!checkForLoops(right, checked)) {
			this.right = right;
		} else {
			this.right = null;
		}
	}
	
	public Morpheme(SyllableString sounds, String meaning) {
		this.sounds = sounds;
		this.meaning = meaning;
		this.mt = MorphemeType.FREE;
		this.left = null;
		this.right = null;
	}
	
	public Morpheme(SyllableString sounds, String meaning, Morpheme left, Morpheme right) {
		this.sounds = sounds;
		this.meaning = meaning;
		this.mt = MorphemeType.FREE;
		ArrayList<Morpheme> checked = new ArrayList<>();
		checked.add(this);
		if (!checkForLoops(left, checked)) {
			this.left = left;
		} else {
			this.left = null;
		}
		checked.clear();
		checked.add(this);
		if (!checkForLoops(right, checked)) {
			this.right = right;
		} else {
			this.right = null;
		}	 
	}
	
	public Morpheme(Morpheme left, Morpheme right, MorphemeType mt) {
		this.mt = mt;
		ArrayList<Morpheme> checked = new ArrayList<>();
		checked.add(this);
		if (!checkForLoops(left, checked)) {
			this.left = left;
		} else {
			this.left = null;
		}
		checked.clear();
		checked.add(this);
		if (!checkForLoops(right, checked)) {
			this.right = right;
		} else {
			this.right = null;
		}
		
		if (left != null && right != null) {
			this.sounds = left.getSounds().concat(right.getSounds());
			this.meaning = left.getMeaning() + "." + right.getMeaning();
		} else if (left != null) {
			this.sounds = left.getSounds();
			this.meaning = left.getMeaning();
		} else if (right != null) {
			this.sounds = right.getSounds();
			this.meaning = right.getMeaning();
		} else {
			this.sounds = new SyllableString();
			this.meaning = "";
		}
	}
	
	public Morpheme(Phonology p, String sounds, String meaning, MorphemeType mt) {
		this.sounds = new SyllableString(p, sounds);
		this.meaning = meaning;
		this.mt = mt;
		this.left = null;
		this.right = null;
	}
	
	public Morpheme(Phonology p, String sounds, String meaning, MorphemeType mt, Morpheme left, Morpheme right) {
		this.sounds = new SyllableString(p, sounds);
		this.meaning = meaning;
		this.mt = mt;
		ArrayList<Morpheme> checked = new ArrayList<>();
		checked.add(this);
		if (!checkForLoops(left, checked)) {
			this.left = left;
		} else {
			this.left = null;
		}
		checked.clear();
		checked.add(this);
		if (!checkForLoops(right, checked)) {
			this.right = right;
		} else {
			this.right = null;
		}
	}
	
	public Morpheme(Phonology p, String sounds, String meaning) {
		this.sounds = new SyllableString(p, sounds);
		this.meaning = meaning;
		this.mt = MorphemeType.FREE;
		this.left = null;
		this.right = null;
	}
	
	public Morpheme(Phonology p, String sounds, String meaning, Morpheme left, Morpheme right) {
		this.sounds = new SyllableString(p, sounds);
		this.meaning = meaning;
		this.mt = MorphemeType.FREE;
		ArrayList<Morpheme> checked = new ArrayList<>();
		checked.add(this);
		if (!checkForLoops(left, checked)) {
			this.left = left;
		} else {
			this.left = null;
		}
		checked.clear();
		checked.add(this);
		if (!checkForLoops(right, checked)) {
			this.right = right;
		} else {
			this.right = null;
		}
	}
	
	public SyllableString getSounds() {
		return new SyllableString(sounds);
	}
	
	public String getMeaning() {
		return meaning;
	}
	
	public MorphemeType getType() {
		return mt;
	}
	
	public Morpheme getLeft() {
		return left;
	}
	
	public Morpheme getRight() {
		return right;
	}
	
	public Morpheme setLeft(Morpheme left) {
		ArrayList<Morpheme> checked = new ArrayList<>();
		checked.add(this);
		if (!checkForLoops(left, checked)) {
			return new Morpheme(this.sounds, this.meaning, this.mt, left, this.right);
		} else {
			return this;
		}
	}
	
	public Morpheme setRight(Morpheme right) {
		ArrayList<Morpheme> checked = new ArrayList<>();
		checked.add(this);
		if (!checkForLoops(right, checked)) {
			return new Morpheme(this.sounds, this.meaning, this.mt, this.left, right);
		} else {
			return this;
		}
	}
	
	
	public static Element toXML(Morpheme m) throws ParserConfigurationException {
		DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Document doc = builder.newDocument();
        Element root = doc.createElement("morpheme");
        //sounds, meaning, type, left+right children
        Element sounds = doc.createElement("sounds");
        sounds.appendChild(doc.importNode(SyllableString.toXML(m.sounds), true));
        root.appendChild(sounds);
        
        // TODO: have some sort of way to allow for the meaning of a word to be used by the computer
        Element meaning = doc.createElement("meaning");
        meaning.setTextContent(m.meaning);
        root.appendChild(meaning);
        
        Element type = doc.createElement("type");
        type.setTextContent(m.mt.name());
        root.appendChild(type);
        
        if (m.left != null) {
        	Element left = doc.createElement("left");
        	left.appendChild(doc.importNode(Morpheme.toXML(m.left), true));
        	root.appendChild(left);
        }
        if (m.right != null) {
        	Element right = doc.createElement("right");
        	right.appendChild(doc.importNode(Morpheme.toXML(m.right), true));
        	root.appendChild(right);
        }
        
        
		return root;
	}

	
	public static Morpheme fromXML(Element e, Phonology p) throws InvalidXMLException {
		SyllableString sounds = null;
		String meaning = "";
		Morpheme left = null;
		Morpheme right = null;
		MorphemeType mt = MorphemeType.NULL;
		
		if (e.getTagName().equals("morpheme")) {
			NodeList nl = e.getChildNodes();
			for (int i = 0; i < nl.getLength(); i++) {
				if (nl.item(i).getNodeType() == Node.ELEMENT_NODE) {
					Element child = (Element) nl.item(i);
					
					switch (child.getTagName()) {
						case "sounds":
							Element soundsE = extractFirstChild(child.getChildNodes());
							sounds = SyllableString.fromXML(soundsE, p);
							break;
						case "meaning":
							meaning = child.getTextContent();
							break;
						case "left":
							Element leftE = extractFirstChild(child.getChildNodes());
							left = Morpheme.fromXML(leftE, p);
							break;
						case "right":
							Element rightE = extractFirstChild(child.getChildNodes());
							right = Morpheme.fromXML(rightE, p);
							break;
						case "type":
							try {
								mt = MorphemeType.valueOf(child.getTextContent());
							} catch (Exception e1) {
								mt = MorphemeType.NULL;
							}
							break;
						default:
							break;
					}
				}
			}
			
			return new Morpheme(sounds, meaning, mt, left, right);
		} else {
			throw new InvalidXMLException("Node name not expected name! Expected: morpheme; Actual: " + e.getTagName());
		}
	}
	
	private static Element extractFirstChild(NodeList nl) {
		for (int i = 0; i < nl.getLength(); i++) {
			Node n = nl.item(i);
			if (n.getNodeType() == Node.ELEMENT_NODE) {
				Element e = (Element) n;
				return e;
			}
		}
		return null;
	}
	
	/**
	 * Checks for loops of a parent -> child -> parent type. Explicitly does not check for two separate parents sharing the same child
	 * @param m The morpheme to check for loops
	 * @param checked The list of previously-checked parents
	 * @return true if there's an illegal loop, false otherwise
	 */
	private static boolean checkForLoops(Morpheme m, ArrayList<Morpheme> checked) {
		if (m == null) {
			return false;
		} else if (checked.contains(m)) {
			for (int i = 0; i < checked.size(); i++) {
				if (checked.get(i) == m) {
					return true;
				}
			}
		}
		checked.add(m);
		ArrayList<Morpheme> leftList = new ArrayList<>();
		leftList.addAll(checked);
		ArrayList<Morpheme> rightList = new ArrayList<>();
		rightList.addAll(checked);
		return checkForLoops(m.left, leftList) || checkForLoops(m.right, rightList);
	}
	
	@Override
	public int hashCode() {
		int childHash = 0;
		if (left != null) {
			childHash = childHash ^ left.hashCode();
		}
		if (right != null) {
			childHash = childHash ^ right.hashCode() * 31;
		}
		return sounds.hashCode() ^ meaning.hashCode() ^ childHash ^ mt.toString().hashCode();
	}
	
	@Override
	public boolean equals(Object o) {
		if (o instanceof Morpheme) {
			Morpheme m = (Morpheme) o;
			return Objects.equals(this.sounds, m.sounds) && Objects.equals(this.meaning, m.meaning) &&
					Objects.equals(this.mt, m.mt) && Objects.equals(this.left, m.left) && Objects.equals(this.right, m.right);
		}
		return false;
	}
	
	@Override
	public String toString() {
		return "[" + Objects.toString(sounds) + "] '" + meaning + "', " + Objects.toString(mt) + 
				", (" + Objects.toString(left) + ", " + Objects.toString(right) + ")";
	}
	
}
