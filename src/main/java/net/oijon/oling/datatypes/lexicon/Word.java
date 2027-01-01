package net.oijon.oling.datatypes.lexicon;

import java.util.ArrayList;
import java.util.Date;

import net.oijon.oling.datatypes.InvalidXMLException;
import net.oijon.oling.datatypes.language.Language;
import net.oijon.oling.datatypes.lexicon.morpheme.Morpheme;
import net.oijon.oling.datatypes.phonology.Phonology;
import net.oijon.oling.datatypes.phonology.surface.SyllableString;
import net.oijon.oling.datatypes.tags.Multitag;
import net.oijon.oling.datatypes.tags.Tag;
import net.oijon.oling.info.Info;
import net.oijon.olog.Log;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

//last edit: 1/1/27 -N3

/**
 * A dictionary entry for a given morpheme. Stores dictionary metadata as well.
 * @author alex
 */

public class Word {

	public static Log log = Info.log;
	
	private Morpheme m;
	private WordProperties wp = new WordProperties();
	// TODO: move classes to the morpheme level.
	private ArrayList<String> classes = new ArrayList<String>();
	
	/**
	 * Creates a word
	 * @param name The word in question
	 * @param meaning What the word means
	 * @deprecated as of 3.3.0, as Morpheme should be used instead. This will give broken pronunciations!
	 */
	public Word(String name, String meaning) {
		wp.setProperty(WordProperty.NAME, name);
		m = new Morpheme(new SyllableString(Language.NULL.getPhono(), name), meaning);
		//TODO: automatically get IPA from name via orthography
	}

	/**
	 * Copy constructor
	 * @param w The word to be copied
	 */
	public Word(Word w) {
		this.wp = new WordProperties(w.getProperties());
		this.m = w.m;
	}
	
	/**
	 * Gets the word properties
	 * @return The properties of the word
	 */
	public WordProperties getProperties() {
		return wp;
	}
	
	public Morpheme getMorpheme() {
		return m;
	}
	
	public void setMorpheme(Morpheme m) {
		this.m = m;
	}
	
	public String getName() {
		return wp.getProperty(WordProperty.NAME);
	}
	
	public String getEtymology() {
		return wp.getProperty(WordProperty.ETYMOLOGY);
	}
	
	public void setName(String name) {
		wp.setProperty(WordProperty.NAME, name);
	}
	
	public void setEtymology(String etymology) {
		wp.setProperty(WordProperty.ETYMOLOGY, etymology);
	}
	
	/**
	 * Parses a word via a multitag.
	 * WARNING: This will most likely result in garbled pronunciation! Repair by passing the phonology to fixMorpheme() after running.
	 * 
	 * If you are using a lexicon, try {@link net.oijon.oling.LegacyParser#parseLexicon()} instead
	 * @param wordTag The multitag to parse
	 * @return A word object from the given multitag
	 * @throws Exception Thrown when unable to get expected children
     * @deprecated since 3.0.0, as OLing now uses XML
	 */
	@Deprecated
	public static Word parse(Multitag wordTag) throws Exception {
		Tag valueTag = wordTag.getDirectChild("wordname");
		Tag meaningTag = wordTag.getDirectChild("meaning");
		Word word = new Word(valueTag.value(), meaningTag.value());
		// current tag string very useful for debugging this try/catch here :)
		String currentTag = "";
		Morpheme morpheme = new Morpheme(null, meaningTag.value());
		try {
			currentTag = "pronounciation";
			Tag pronunciationTag = wordTag.getDirectChild("pronounciation");
			morpheme = new Morpheme(new SyllableString(Language.NULL.getPhono(), pronunciationTag.value()), meaningTag.value());
			
			currentTag = "etymology";
			Tag etymologyTag = wordTag.getDirectChild("etymology");
			word.getProperties().setProperty(WordProperty.ETYMOLOGY, etymologyTag.value());
			//TODO: Attempt to find ID of source language in Susquehanna folder. If not found, revert to null.
			//Tag sourceLanguageTag = wordTag.getDirectChild("sourceLanguage");
			//word.setSourceLanguage(null);
			currentTag = "creationDate";
			Tag creationDateTag = wordTag.getDirectChild("creationDate");
			word.getProperties().setCreationDate(new Date(Long.parseLong(creationDateTag.value())));
			currentTag = "editDate";
			Tag editDateTag = wordTag.getDirectChild("editDate");
			word.getProperties().setEditDate(new Date(Long.parseLong(editDateTag.value())));
		} catch (Exception e) {
			log.warn("Could not find optional property " + currentTag + " for '" + valueTag.value() + 
					"'. Was this word added manually?");
			e.printStackTrace();
		}
		
		word.setMorpheme(morpheme);
		return word;
	}
	
	/**
	 * Sets metadata for a word
	 * @param wp The metadata for the word
	 */
	public void setProperties(WordProperties wp) {
		this.wp = new WordProperties(wp);
	}


	@Override
	public boolean equals(Object obj) {
		if (obj instanceof Word) {
			Word w = (Word) obj;
			// does not check for synonyms or homonyms, see issue #4
			if (w.getProperties().equals(wp)) {
				return true;
			}
		}
		return false;
	}
	
	@Override
	public String toString() {
		String returnString = "wordname:" + wp.getProperty(WordProperty.NAME) + "\n" +
				"morpheme:" + m.toString() + "\n" +
				"etymology:" + wp.getProperty(WordProperty.ETYMOLOGY) + "\n" +
				"creationDate:" + wp.getCreationDate().getTime() + "\n" +
				"editDate:" + wp.getEditDate().getTime() + "\n";

		returnString += "classes:\n";
		for (int i = 0; i < classes.size(); i++) {
			returnString += "   " + classes.get(i) + "\n";
		}
		return returnString;
	}

    public static Element toXML(Word w) throws ParserConfigurationException {
        DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Document doc = builder.newDocument();
        Element root = doc.createElement("word");

        Element name = doc.createElement("name");
        name.appendChild(doc.createTextNode(w.wp.getProperty(WordProperty.NAME)));

        Element morpheme = doc.createElement("morpheme");
        morpheme.appendChild(doc.importNode(Morpheme.toXML(w.m), true));

        Element etymology = doc.createElement("etymology");
        etymology.appendChild(doc.createTextNode(w.wp.getProperty(WordProperty.ETYMOLOGY)));

        Element created = doc.createElement("timeCreated");
        created.appendChild(doc.createTextNode(w.wp.getCreationDate().toInstant().toEpochMilli() + ""));

        Element edited = doc.createElement("timeEdited");
        edited.appendChild(doc.createTextNode(w.wp.getEditDate().toInstant().toEpochMilli() + ""));
        root.appendChild(edited);

        Element classes = doc.createElement("classes");
        for (String s : w.classes) {
            Element wordclass = doc.createElement("class");
            wordclass.appendChild(doc.createTextNode(s));
            classes.appendChild(wordclass);
        }

        root.appendChild(name);
        root.appendChild(morpheme);
        root.appendChild(etymology);
        root.appendChild(created);
        root.appendChild(classes);

        return root;
    }

    public static Word fromXML(Element e, Phonology p) throws InvalidXMLException {
        if (e.getTagName().equals("word")) {
        	Word w = new Word("", "");
            NodeList nl = e.getChildNodes();
            String pronunciation = "";
        	String meaning = "";
        	Morpheme morpheme = null;
            for (int i = 0; i < nl.getLength(); i++) {
                // Note that this doesn't throw an exception if it can't find any of the elements.
                // This is intentional, as they should just be null if that's the case.
                switch (nl.item(i).getNodeName()) {
                    case "name":
                        w.setName(nl.item(i).getTextContent());
                        break;
                    case "meaning":
                    	// legacy
                    	meaning = nl.item(i).getTextContent();
                        break;
                    case "pronunciation":
                    	// legacy
                        pronunciation = nl.item(i).getTextContent();
                        break;
                    case "morpheme":
                    	if (nl.item(i).getNodeType() == Node.ELEMENT_NODE) {
                    		Element mE = (Element) nl.item(i);
                    		morpheme = Morpheme.fromXML(mE, p);
                    	}
                    	break;
                    case "etymology":
                        w.wp.setProperty(WordProperty.ETYMOLOGY, nl.item(i).getTextContent());
                        break;
                    case "timeCreated":
                        w.wp.setCreationDate(new Date(Long.parseLong(nl.item(i).getTextContent())));
                        break;
                    case "timeEdited":
                        w.wp.setEditDate(new Date(Long.parseLong(nl.item(i).getTextContent())));
                        break;
                    case "classes":
                        NodeList classList = nl.item(i).getChildNodes();
                        for (int j = 0; j < classList.getLength(); j++) {
                            if (classList.item(j).getNodeName().equals("class")) {
                                w.classes.add(classList.item(j).getTextContent());
                            }
                        }
                        break;
                    default:
                        // TODO: add synonyms and homonyms
                }                
            }
            if (morpheme == null) {
            	morpheme = new Morpheme(p, pronunciation, meaning);
            	log.warn("Parsed legacy word \"" + w.getName() + "\"! (Converting to morpheme word)");
            }
            
            if (!pronunciation.equals("")) {
            	morpheme = new Morpheme(p, pronunciation, morpheme.getMeaning(), morpheme.getType(), morpheme.getLeft(), morpheme.getRight());
            }
            if (!meaning.equals("")) {
            	morpheme = new Morpheme(morpheme.getSounds(), meaning, morpheme.getType(), morpheme.getLeft(), morpheme.getRight());
            }
            
            w.m = morpheme;
            return w;
        } else {
            throw new InvalidXMLException("Node name not expected name! Expected: word; Actual: " + e.getTagName());
        }
    }
    
    public void fixMorpheme(Phonology p) {
    	this.m = new Morpheme(new SyllableString(p, m.getSounds()), m.getMeaning(), m.getType(), m.getLeft(), m.getRight());
    }
}
