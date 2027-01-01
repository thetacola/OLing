package net.oijon.oling.datatypes.lexicon;

import java.time.Instant;
import java.util.Date;
import java.util.Objects;

import net.oijon.oling.info.Info;
import net.oijon.olog.Log;

/**
 * Metadata for word objects
 * @author alex
 * @deprecated as of 3.3.0, as this will in the future just be merged into the Word class
 */
@Deprecated
public class WordProperties {

	public static Log log = Info.log;
	// 0 = name, 1 = meaning, 2 = pronounciation, 3 = etymology
	private String name = "";
	private String etymology = "";
	// 0 = creation date, 1 = edit date
	private Date[] dates = {Date.from(Instant.now()), Date.from(Instant.now())};
	
	/**
	 * Creates empty metadata
	 */
	public WordProperties() {
		
	}
	
	/**
	 * Copy constructor
	 * @param wp The properties to copy from
	 */
	public WordProperties(WordProperties wp) {
		name = wp.name;
		etymology = wp.etymology;
		dates[0] = wp.getCreationDate();
		dates[1] = wp.getEditDate();
	}
	
	/**
	 * Gets a given property from metadata
	 * @param wp The property to get
	 * @return The value of the given property
	 */
	public String getProperty(WordProperty wp) {
		switch(wp) {
			case NAME: return name;
			case ETYMOLOGY: return etymology;
		}
		return " ";
	}
	
	/**
	 * Gets the creation date of a word. 
	 * @return The date the word was created
	 */
	public Date getCreationDate() {
		return (Date) dates[0].clone();
	}
	
	/**
	 * Gets the edit date of a word
	 * @return The date the word was last edited
	 */
	public Date getEditDate() {
		return (Date) dates[1].clone();
	}
	
	/**
	 * Sets a property with a given value and property.
	 * Note that this does not work for dates.
	 * @param wp The property to change
	 * @param value The new value of the property
	 */
	public void setProperty(WordProperty wp, String value) {
		switch(wp) {
			case NAME:
                name = value;
			    break;
			case ETYMOLOGY:
                etymology = value;
			    break;
		}
	}
	
	/**
	 * Sets the creation date of the word
	 * @param creationDate The date the word was created
	 */
	public void setCreationDate(Date creationDate) {
		dates[0] = (Date) creationDate.clone();
	}
	/**
	 * Sets the edit date of the word
	 * @param editedDate The date the word was last edited
	 */
	public void setEditDate(Date editedDate) {
		dates[1] = (Date) editedDate.clone();
	}
	
	@Override
	public boolean equals(Object o) {
		// does not check edited date, as that can still be different
		if (o instanceof WordProperties) {
			WordProperties wp = (WordProperties) o;
			return Objects.equals(name, wp.name) && Objects.equals(etymology, wp.etymology) && Objects.deepEquals(dates, wp.dates);
		}
		return false;
	}
	
}
