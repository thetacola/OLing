package net.oijon.oling.datatypes.phonology.table;

import net.oijon.oling.datatypes.InvalidXMLException;
import net.oijon.oling.datatypes.phonology.feature.FeaturalDatatype;
import net.oijon.oling.datatypes.phonology.feature.Feature;
import net.oijon.oling.datatypes.phonology.feature.FeatureLevel;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import java.util.ArrayList;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

/**
 * Creates the equivalent of an individual phoneme on the IPA chart
 */
public class Phoneme extends FeaturalDatatype {

    private int index;
    private String sound;
    private int sonorancy = -1;
    
    /**
     * Creates a phoneme with a given sound in a string. Note that if this is to be used in a PhonoTable, it needs
     * an index to work properly!
     * @param sound The sound this phoneme represents
     */
    public Phoneme(String sound) {
    	initFeatures();
        this.sound = sound;
        index = 0;
    }

    /**
     * Creates a phoneme with a given sound in a string and an index relative to its PhonoCell
     * @param sound The sound this phonemem represents
     * @param index The index of this sound inside its PhonoCell
     */
    public Phoneme(String sound, int index) {
    	initFeatures();
        this.sound = sound;
        this.index = index;
    }

    /**
     * Gets the index of this phoneme inside its cell
     * @return The index in question
     */
    public int getIndex() {
        return index;
    }

    /**
     * Gets the string of the sound this phoneme represents
     * @return The sound in question
     */
    public String getSound() {
        return sound;
    }

    /**
     * Gets the sonorancy of the given phoneme
     * @return The sonorancy of the given phoneme
     */
    public int getSonorancy() {
    	return sonorancy;
    }
    
    /**
     * Sets the index of this phoneme inside its cell
     * @param index The new index to use
     */
    public void setIndex(int index) {
        this.index = index;
    }

    /**
     * Sets the string of the sound this phoneme represents
     * @param sound The new sound to use
     */
    public void setSound(String sound) {
        this.sound = sound;
    }
    
    /**
     * Sets the sonorancy of the phoneme. Note that this will likely be overwritten by the PhonoSystem
     * to make it properly conform with the configured sonorancy tree.
     * @param sonorancy The sonorancy value for the phoneme
     */
    public void setSonorancy(int sonorancy) {
    	this.sonorancy = sonorancy;
    }
    
    public static Element toXML(Phoneme p) throws ParserConfigurationException {
        DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Document doc = builder.newDocument();
        Element root = doc.createElement("sound");
        root.setAttribute("index", p.index + "");
        if (!p.sound.equals("*") && !p.sound.equals("#")) {
            Element charElement = doc.createElement("char");
            charElement.appendChild(doc.createTextNode(p.sound));
            root.appendChild(charElement);
            for (Feature f : p.features.values()) {
            	if (f.getValue() && f.getLevel() == FeatureLevel.SOUND) {
            		root.appendChild(doc.importNode(Feature.toXML(f), true));
            	}
            }
        }

        return root;
    }

    public static Phoneme fromXML(Element e) throws InvalidXMLException {
        if (e.getTagName().equals("sound")) {
        	Phoneme p = new Phoneme("");
        	p.initFeatures();
            p.index = Integer.parseInt(e.getAttribute("index"));
            
            boolean complex = false;
            for (int i = 0; i < e.getChildNodes().getLength(); i++) {
            	Node child = e.getChildNodes().item(i);
            	if (child.getNodeType() == Node.ELEMENT_NODE) {
            		// technically considered complex at this point, though the marker
            		// is moved into the name check to prevent null sounds
            		Element childE = (Element) child;
            		if (childE.getTagName().equals("char")) {
            			complex = true;
            			p.sound = childE.getTextContent();
            		} else if (childE.getTagName().equals("feature")) {
            			Feature f = Feature.fromXML(childE, p.level);
            			p.addFeature(f);
            		}
            	}
            }
            if (!complex) {
            	p.sound = e.getTextContent();
            }
            return p;
        } else {
            throw new InvalidXMLException("Node name not expected name! Expected: sound; Actual: " + e.getTagName());
        }
    }
    
    @Override
    public Phoneme find(String value) {
    	if (value.equals(sound)) {
    		return this;
    	}
    	return null;
    }
    
    @Override
    public ArrayList<Phoneme> getAllPhonemes() {
    	ArrayList<Phoneme> list = new ArrayList<>();
    	
    	list.add(this);
    	
    	return list;
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof Phoneme) {
            Phoneme p = (Phoneme) o;
            if (p.features.size() == features.size()) {
            	ArrayList<String> keys = new ArrayList<>(features.keySet());
            	for (String key : keys) {
            		if (!p.features.get(key).equals(features.get(key))) {
            			return false;
            		}
            	}
            	return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        String returnString = "[" + index + ": " + sound + "]";
        return returnString;
    }

	@Override
	protected void initFeatures() {
		super.level = FeatureLevel.SOUND;
	}
}
