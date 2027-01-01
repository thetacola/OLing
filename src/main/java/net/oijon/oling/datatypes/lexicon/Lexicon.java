package net.oijon.oling.datatypes.lexicon;

import java.util.ArrayList;

import net.oijon.oling.datatypes.InvalidXMLException;
import net.oijon.oling.datatypes.phonology.Phonology;
import net.oijon.oling.datatypes.phonology.surface.SyllableString;
import net.oijon.olog.Log;

import net.oijon.oling.info.Info;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

//last edit: 12/16/25 -N3

/**
 * The words and meaning of a language
 * @author alex
 *
 */
public class Lexicon {

	private ArrayList<Word> wordList = new ArrayList<Word>();
	
	static Log log = Info.log;
	
	/**
	 * Creates an empty lexicon.
	 */
	public Lexicon() {
		
	}
	
	/**
	 * Creates a lexicon from an ArrayList of words
	 * @param words The ArrayList of words to use.
	 */
	public Lexicon(ArrayList<Word> words) {
		for (int i = 0; i < words.size(); i++) {
			this.addWord(words.get(i));
		}
	}

	/**
	 * Copy constructor
	 * @param l The lexicon to copy
	 */
	public Lexicon(Lexicon l) {
		for (int i = 0; i < l.wordList.size(); i++) {
			this.addWord(l.getWord(i));
		}
	}
	
	/**
	 * Adds a word to the lexicon
	 * @param word The word to be added
	 */
	public void addWord(Word word) {
		wordList.add(word);
	} 
	
	/**
	 * Removes a word from the lexicon
	 * @param word The word to be removed
	 */
	public void removeWord(Word word) {
		for (int i = 0; i < wordList.size(); i++) {
			Word checkWord = wordList.get(i);
			if (checkWord.getMorpheme().equals(word.getMorpheme())) {
				wordList.remove(i);
			}
		}
	}
	
	/**
	 * Gets the amount of words in the lexicon
	 * @return The amount of words in the lexicon
	 */
	public int size() {
		return wordList.size();
	}
	
	/**
	 * Gets a word in a lexicon via index number
	 * @param i The index number to use
	 * @return The word at position i
	 */
	public Word getWord(int i) {
		return wordList.get(i);
	}
	
	public void fixMorphemes(Phonology p) {
		for (Word w : wordList) {
			SyllableString ss = w.getMorpheme().getSounds();
			SyllableString newSS = new SyllableString(p, ss);
			log.debug(w.getName() + " - " + w.getMorpheme().toString());
			log.debug(ss + " -> " + newSS);
			if (!ss.equals(newSS)) {
				log.warn("Words in lexicon not using correct phonology or using legacy format! Fixing...");
				for (Word w1 : wordList) {
					w1.fixMorpheme(p);
				}
				break;
			}
		}
	}
	
	@Override
	public String toString() {
		String returnString = "===Lexicon Start===\n";
		for (int i = 0; i < wordList.size(); i++) {
			returnString += wordList.get(i).toString() + "\n";
		}
		returnString += "===Lexicon End===";
		return returnString;
	}
	
	@Override
	public boolean equals(Object obj) {
		if (obj instanceof Lexicon) {
			Lexicon l = (Lexicon) obj;
			if (wordList.containsAll(l.wordList) &
					l.wordList.containsAll(wordList)) {
				return true;
			}
		}
		return false;
	}

    public static Element toXML(Lexicon l) throws ParserConfigurationException {
        DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Document doc = builder.newDocument();
        Element root = doc.createElement("lexicon");

        for (Word w : l.wordList) {
            root.appendChild(doc.importNode(Word.toXML(w), true));
        }

        return root;
    }

    public static Lexicon fromXML(Element e, Phonology p) throws InvalidXMLException {
        if (e.getTagName().equals("lexicon")) {
        	Lexicon l = new Lexicon();
            NodeList nl = e.getChildNodes();
            for (int i = 0; i < nl.getLength(); i++) {
                if (nl.item(i).getNodeName().equals("word") && nl.item(i).getNodeType() == Node.ELEMENT_NODE) {
                    Word w = Word.fromXML((Element) nl.item(i), p);
                    l.wordList.add(w);
                }
            }
            return l;
        } else {
            throw new InvalidXMLException("Node name not expected name! Expected: lexicon; Actual: " + e.getTagName());
        }
    }
}
