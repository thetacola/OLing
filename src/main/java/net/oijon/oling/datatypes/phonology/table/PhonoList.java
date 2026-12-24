package net.oijon.oling.datatypes.phonology.table;

import net.oijon.oling.datatypes.InvalidXMLException;
import net.oijon.oling.datatypes.phonology.feature.FeaturalDatatype;
import net.oijon.oling.datatypes.phonology.feature.Feature;
import net.oijon.oling.datatypes.phonology.feature.FeatureLevel;
import net.oijon.oling.info.Info;
import net.oijon.olog.Log;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

// last edited: 5/3/26 -N3

/**
 * Lists out sounds that exist in a phono system, though may not particularly fit well in a table
 */
public class PhonoList extends PhonoCell {

	private static Log log = Info.log;
	private String name;

	public PhonoList() {
		super();
		initFeatures();
	}

	public PhonoList(String name) {
		super();
		this.name = name;
		initFeatures();
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public static Element toXML(PhonoList pl) throws ParserConfigurationException {
		pl.initFeatures();
		DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
		Document doc = builder.newDocument();
		Element root = doc.createElement("list");
		root.setAttribute("name", pl.name);
		
		for (Feature f : pl.features.values()) {
			Element fe = (Element) doc.importNode(Feature.toXML(f), true);
			root.appendChild(fe);
		}
		
		for (FeaturalDatatype fxd : pl.lowerObj) {
			if (fxd instanceof Phoneme) {
				Phoneme p = (Phoneme) fxd;
				Element pe = (Element) doc.importNode(Phoneme.toXML(p), true);
				root.appendChild(pe);
			}
		}

		return root;
	}

	public static PhonoList fromXML(Element e) throws InvalidXMLException {
		if (e.getTagName().equals("list")) {
			PhonoList pl = new PhonoList();
			pl.initFeatures();
			pl.name = e.getAttribute("name");
			String attrPart = e.getAttribute("part");
		    switch (attrPart) {
		    	case "": 
		    	case "NONE":
		    		break;
		    	case "ONSET":
		    		pl.features.put("SYLLPART_ONSET", new Feature("SYLLPART_ONSET", true, FeatureLevel.TABLE));
		    		break;
		    	case "NUCLEUS":
		    		pl.features.put("SYLLPART_NUCLEUS", new Feature("SYLLPART_NUCLEUS", true, FeatureLevel.TABLE));
		    		break;
		    	case "CODA":
		    		pl.features.put("SYLLPART_CODA", new Feature("SYLLPART_CODA", true, FeatureLevel.TABLE));
		    		break;
		    	case "ONSET_NUCLEUS":
		    		pl.features.put("SYLLPART_ONSET", new Feature("SYLLPART_ONSET", true, FeatureLevel.TABLE));
		    		pl.features.put("SYLLPART_NUCLEUS", new Feature("SYLLPART_NUCLEUS", true, FeatureLevel.TABLE));
		    		break;
		    	case "NUCLEUS_CODA":
		    		pl.features.put("SYLLPART_NUCLEUS", new Feature("SYLLPART_NUCLEUS", true, FeatureLevel.TABLE));
		    		pl.features.put("SYLLPART_CODA", new Feature("SYLLPART_CODA", true, FeatureLevel.TABLE));
		    		break;
		    	case "ONSET_CODA":
		    		pl.features.put("SYLLPART_ONSET", new Feature("SYLLPART_ONSET", true, FeatureLevel.TABLE));
		    		pl.features.put("SYLLPART_CODA", new Feature("SYLLPART_CODA", true, FeatureLevel.TABLE));
		    		break;
		    	case "ANY":
		    		pl.features.put("SYLLPART_ONSET", new Feature("SYLLPART_ONSET", true, FeatureLevel.TABLE));
		    		pl.features.put("SYLLPART_NUCLEUS", new Feature("SYLLPART_NUCLEUS", true, FeatureLevel.TABLE));
		    		pl.features.put("SYLLPART_CODA", new Feature("SYLLPART_CODA", true, FeatureLevel.TABLE));
		    		break;
		    	default:
		    		log.warn("Found attribute for syllable part on list " + pl.name + 
		    				", though matched with no known value! Given: " + attrPart);
		    }
			NodeList nl = e.getChildNodes();
			for (int i = 0; i < nl.getLength(); i++) {
				Node n = nl.item(i);
				if (n.getNodeName().equals("sound") && n.getNodeType() == Node.ELEMENT_NODE) {
					Phoneme p = Phoneme.fromXML((Element) n);
					pl.lowerObj.add(p);
				} else if (n.getNodeName().equals("feature") && n.getNodeType() == Node.ELEMENT_NODE) {
					Feature f = Feature.fromXML((Element) n, pl.level);
					pl.features.put(f.getName(), f);
				}
			}
			return pl;
		} else {
			throw new InvalidXMLException("Node name not expected name! Expected: list; Actual: " + e.getTagName());
		}
	}
	
	@Override
	protected void initFeatures() {
		super.level = FeatureLevel.TABLE;
	}

}
