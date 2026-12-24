package net.oijon.oling.datatypes.phonology.feature.sonorancy;

import java.util.ArrayList;
import java.util.HashMap;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import net.oijon.oling.datatypes.InvalidXMLException;
import net.oijon.oling.datatypes.phonology.feature.Feature;
import net.oijon.oling.datatypes.phonology.surface.Sound;
import net.oijon.oling.datatypes.phonology.table.Phoneme;

public class SonorancyTree{

	SonorancyNode root = new SonorancyNode();
	
	public SonorancyTree() {
		
	}
	
	public SonorancyTree(Feature feature) {
		root = new SonorancyNode(feature);
	}
	
	public void calcAllValues() {
		ArrayList<SonorancyNode> visited = new ArrayList<>();
		int maxDepth = root.findDeepest(visited);
		visited.clear();
		visited.add(root);
		
		if (root.left != null) {
			root.left.calcValue(0, true, 1, maxDepth, visited);
		}
		if (root.right != null) {
			root.right.calcValue(0, false, 1, maxDepth, visited);
		}
	}
	
	public SonorancyNode getRoot() {
		return root;
	}
	
	@Deprecated
	public int getPhonemeValue(Phoneme p) {
		return root.getValue(p);
	}
	
	public int getValue(Sound s) {
		return root.getValue(s);
	}
	
	public int getValue(Phoneme p) {
		return root.getValue(p);
	}
	
	public int getValue(HashMap<String, Feature> hm) {
		return root.getValue(hm);
	}

	public static Element toXML(SonorancyTree st) throws ParserConfigurationException {
		DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
		Document doc = builder.newDocument();
		Element root = doc.createElement("sonorancy");
		
		root.appendChild(doc.importNode(st.root.toXML(), true));
		return root;
	}
	
	public static SonorancyTree fromXML(Element e) throws InvalidXMLException {
		NodeList nl = e.getChildNodes();
		SonorancyTree st = new SonorancyTree();
		for (int i = 0; i < nl.getLength(); i++) {
			Node n = nl.item(i);
			if (n.getNodeType() == Node.ELEMENT_NODE) {
				Element ne = (Element) n;
				if (ne.getTagName().equals("son-feature")) {
					st.root = new SonorancyNode(ne);
				}
			}
		}
		
		st.calcAllValues();
		return st;
	}
	
	@Override
	public boolean equals(Object o) {
		if (o instanceof SonorancyTree) {
			SonorancyTree st = (SonorancyTree) o;
			if (st.root.equals(root)) {
				return true;
			}
		}
		return false;
	}
}
