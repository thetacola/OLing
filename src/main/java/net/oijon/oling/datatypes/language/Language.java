package net.oijon.oling.datatypes.language;

import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Scanner;

import net.oijon.oling.datatypes.InvalidXMLException;
import net.oijon.olog.Log;

import net.oijon.oling.info.Info;
import net.oijon.oling.datatypes.lexicon.Lexicon;
import net.oijon.oling.datatypes.orthography.Orthography;
import net.oijon.oling.datatypes.phonology.Phonology;
import net.oijon.oling.datatypes.phonology.table.PhonoSystem;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

//last edit: 5/4/2026 -N3

/**
 * Bundles all parts of a language together into one object
 * @author alex
 *
 */

public class Language {

	public static Log log = Info.log;
	public static final Language NULL = new Language("null");
	
	private LanguageProperties properties = new LanguageProperties();
	private Phonology phono = new Phonology();
	private Lexicon lexicon = new Lexicon();
	private Orthography ortho = new Orthography();
	
	/**
	 * Gets a list of all .language files in a specified directory. Does not currently support looking into subdirectories.
	 * @param f The directory to look in
	 * @return A list of all .language files in a specified directory.
	 */
	public static File[] getLanguageFiles(File f) {
		//TODO: Search in subdirectories as well
		File[] files;
		try {
			FilenameFilter filter = new FilenameFilter() {
	            @Override
	            public boolean accept(File f, String name) {
	            	if (name.startsWith(".")) {
	            		return false;
	            	} else if (name.endsWith(".language")) {
	            		return true;
	            	}
	            	return false;
	            }
	        };
	        files = f.listFiles(filter);
        } catch (Exception e) {
            System.err.println(e.getMessage());
            files = null;
        }
		return files;
	}
	
	public static Language parse(File f) throws ParserConfigurationException, IOException, SAXException, InvalidXMLException {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
		
        Scanner reader = new Scanner(f, StandardCharsets.UTF_8);
        boolean firstLine = true;
        String data = "";
        while (reader.hasNextLine()) {
            if (firstLine) {
                data = reader.nextLine();
                String[] splitData = data.split("<\\?xml");
                if (splitData.length > 1) {
                	data = "<?xml" + splitData[1];
                } else {
                	data = splitData[0];
                }
                firstLine = false;
            } else {
                data += reader.nextLine().strip();
            }
        }
        reader.close();
        Document doc = builder.parse(new InputSource(new StringReader(data)));
        Element element = doc.getDocumentElement();
        return Language.fromXML(element);
        
	}
		
	/**
	 * Creates a Language object
	 * @param name The name of the language
	 */
	public Language(String name) {
		this.properties.setProperty(LanguageProperty.NAME, name);
		//checkPhonoSys();
	}
	
	/**
	 * Copy constructor
	 * @param l The language to copy
	 */
	public Language(Language l) {
		properties = new LanguageProperties(l.getProperties());
		phono = new Phonology(l.phono); 
		lexicon = new Lexicon(l.lexicon);
		ortho = new Orthography(l.ortho);
	}
	
	public LanguageProperties getProperties() {
		return properties;
	}
	
	public void setProperties(LanguageProperties properties) {
		this.properties = properties;
	}
	
	/**
	 * Gets a phonology of a language
	 * @return a Phonology object of the language
	 */
	public Phonology getPhono() {
		return phono;
	}
	
	/**
	 * Sets a new phonology for a language
	 * @param phono The Phonology object to be set
	 */
	public void setPhono(Phonology phono) {
		this.phono = phono;
		checkPhonoSys();
	}
	
	/**
	 * Gets an orthography of a language
	 * @return an Orthography object of the language
	 */
	public Orthography getOrtho() {
		return ortho;
	}
	
	public void setOrtho(Orthography ortho) {
		this.ortho = ortho;
	}	
	
	/**
	 * Gets a lexicon of a language
	 * @return a Lexicon object of the language
	 */
	public Lexicon getLexicon() {
		return lexicon;
	}
	
	/**
	 * Sets a new lexicon for a language
	 * @param lexicon The Lexicon object to be set
	 */
	public void setLexicon(Lexicon lexicon) {
		this.lexicon = lexicon;
	}
	
	/**
	 * Writes a language to a file
	 * @param file The file to write to
	 * @throws IOException Should never be thrown, however would not compile without it. If thrown, something has gone horribly wrong...
	 * @throws TransformerException Thrown when there's an issue with the transformer in particular while writing
	 * @throws ParserConfigurationException Thrown when something goes seriously wrong when turning itself into XML
	 * @throws IncorrectXMLClassException Thrown when the class fails a sanity check of being of its own type
	 */
	public void toFile(File file) throws IOException, TransformerException, ParserConfigurationException {
		properties.setEdited(Date.from(Instant.now()));
		properties.setProperty(LanguageProperty.VERSION_EDITED, Info.getVersion());

		Document doc = Language.toXML(this).getOwnerDocument();
		//log.debug(doc.toString());

        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
        DOMSource source = new DOMSource(doc);
        StreamResult result = new StreamResult(file);
        transformer.transform(source, result);
	}
	
	@Override
	public String toString() {
		String returnString = properties.toString() + "\n" + phono.toString() +
				"\n" + lexicon.toString() + "\n" + ortho.toString();
		return returnString;
	}
	
	/**
	 * Converts a language into a string
	 * @deprecated Since v3.1.0, as it is only for the legacy parser.
	 * @return The string used to store the language in the legacy format
	 */
	@Deprecated
	public String toLegacyString() {
		String returnString = "===Meta Start===\n";
		returnString += "utilsVersion:" + properties.getProperty(LanguageProperty.VERSION_EDITED) + "\n" +
				"name:" + properties.getProperty(LanguageProperty.NAME) + "\n" +
				"id:" + properties.getProperty(LanguageProperty.ID) + "\n" +
				"autonym:" + properties.getProperty(LanguageProperty.AUTONYM) + "\n" +
				"timeCreated:" + properties.getCreated().getTime() + "\n" +
				"lastEdited:" + properties.getEdited().getTime() + "\n" +
				"readonly:" + properties.isReadOnly() + "\n" +
				"parent:" + "null" + "\n" +
				"===Meta End===\n" +
				phono.toString() + "\n" +
				ortho.toString() + "\n" +
				lexicon.toString();
		return returnString;
	}
	
	@Override
	public boolean equals(Object obj) {
		if (obj instanceof Language) {
			Language l = (Language) obj;
			
			if (l.properties.equals(properties) && l.phono.equals(phono) &&
					l.lexicon.equals(lexicon)) {
				/*
				 * Does not check for:
				 * - parent (may be removed in future)
				 * - date edited (will never be equal)
				 * - version edited (may or may not be equal)
				 */
				return true;
			}
		}
		return false;
	}
	
	// TODO: implement hash code

    public static Element toXML(Language l) throws ParserConfigurationException {
    	
        DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Document doc = builder.newDocument();
        Element root = doc.createElement("language");

        Element meta = (Element) doc.importNode(LanguageProperties.toXML(l.properties), true);
        root.appendChild(meta);

        Element phonoE = (Element) doc.importNode(Phonology.toXML(l.phono), true);
        root.appendChild(phonoE);

        Element orthoE = (Element) doc.importNode(Orthography.toXML(l.ortho), true);
        root.appendChild(orthoE);

        // TODO: add grammar

        Element lexiconE = (Element) doc.importNode(Lexicon.toXML(l.lexicon), true);
        root.appendChild(lexiconE);
        
        doc.appendChild(root);

        return root;

    }

    public static Language fromXML(Element e) throws InvalidXMLException {
        if (e.getTagName().equals("language")) {
            NodeList nl = e.getChildNodes();
            
            Language lang;
            LanguageProperties lp = new LanguageProperties();
            String name = "";
            Phonology p = new Phonology();
            Orthography o = new Orthography();
            Lexicon l = new Lexicon();
            // the phonology needs to be found first for other parts to function
            for (int i = 0; i < nl.getLength(); i++) {
            	if (nl.item(i).getNodeType() == Node.ELEMENT_NODE) {
            		Element element = (Element) nl.item(i);
            		if (element.getTagName().equals("phonology")) {
            			p = Phonology.fromXML(element);
            			break;
            		}
            	}
            }
            
            for (int i = 0; i < nl.getLength(); i++) {
                if (nl.item(i).getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) nl.item(i);
                    switch (nl.item(i).getNodeName()) {
                        case "meta":
                            lp = LanguageProperties.fromXML(element);
                            if (!lp.checkID()) {
                            	log.warn("This language appears to have a blank or null ID!");
                            	log.warn("Generating new ID, this may break relations with other languages!");
                            	lp.generateID();
                            }
                            name = lp.getProperty(LanguageProperty.NAME);
                            break;
                        case "orthography":
                            o = Orthography.fromXML(element);
                            break;
                        case "lexicon":
                            l = Lexicon.fromXML(element, p);
                            break;
                        default:

                    }
                }
            }
            lang = new Language(name);
            lang.properties = lp;
            lang.phono = p;
            lang.ortho = o;
            lang.lexicon = l;
            
            lang.checkPhonoSys();
            l.fixMorphemes(p);
            
            return lang;
        } else {
            throw new InvalidXMLException("Node name not expected name! Expected: language; Actual: " + e.getTagName());
        }
    }
    
    private void checkPhonoSys() {
    	try {
	    	if (this.phono.getPhonoSystem().getName().equals("IPA")) {
	    		PhonoSystem ps = this.phono.getPhonoSystem();
	    		PhonoSystem ipa = PhonoSystem.IPA;
	    		if (!ps.equals(ipa)) {
	    			log.warn("Despite being called IPA, this phono system does not match actual IPA!");
	    			log.warn("Changing to IPA, this is most often caused by an update...");
	    			this.phono.setPhonoSystem(ipa);
	    		}
	    	}
    	} catch (NullPointerException e) {
    		// if null, then there's nothing needed to do
    	}
    }
}
