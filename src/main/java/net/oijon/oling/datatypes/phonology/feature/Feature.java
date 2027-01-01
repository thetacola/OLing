package net.oijon.oling.datatypes.phonology.feature;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import net.oijon.oling.datatypes.InvalidXMLException;

public class Feature {

	private String name;
	private boolean value;
	private FeatureLevel level;
	
	public Feature(String name, boolean value, FeatureLevel level) {
		this.name = name;
		this.value = value;
		this.level = level;
	}
	
	/**
	 * Gets the name of a feature
	 * @return The name of the feature
	 */
	public String getName() {
		return name;
	}
	
	/**
	 * Gets the value of a feature. True for +, False for -
	 * @return The value of a feature
	 */
	public boolean getValue() {
		return value;
	}
	
	/**
	 * Sets the value of a feature. Useful for diacritics.
	 * @param value The new value of the feature
	 */
	public void setValue(boolean value) {
		this.value = value;
	}
	
	public FeatureLevel getLevel() {
		return level;
	}
	
	public void setLevel(FeatureLevel level) {
		this.level = level;
	}
	
	@Override
	public boolean equals(Object o) {
		if (o instanceof Feature) {
			Feature f = (Feature) o;
			if (f.getName().equals(name) && f.getValue() == value) {
				return true;
			}
		}
		return false;
	}
	
	@Override
	public String toString() {
		String returnString = "[" + name + ", " + value + ", " +
				this.getLevel().toString() + "]";
		return returnString;
	}

	public static Element toXML(Feature f) throws ParserConfigurationException {
		DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Document doc = builder.newDocument();
        
        Element featureElement = doc.createElement("feature");
		featureElement.setTextContent(f.name);
		
		return featureElement;
	}

	public static Feature fromXML(Element e, FeatureLevel level) throws InvalidXMLException {
		if (e.getTagName().equals("feature")) {
			String textContent = e.getTextContent();
			String name = textContent;
			boolean value = true;
			return new Feature(name, value, level);
		} else {
            throw new InvalidXMLException("Node name not expected name! Expected: feature; Actual: " + e.getTagName());
        }
	}
	
	@Override
	public int hashCode() {
		int multiplier = value ? 1 : -1;
		return multiplier * name.hashCode() + level.toString().hashCode();
	}
	
}
