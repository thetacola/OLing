(ns net.oijon.oling.clojure.InferSurface
	(:refer-clojure :exclude [==])
	(:require [clojure.core.logic :as l])
)
	
(l/defne subseto [sub sup]
	([() _])
	([[head . tail] _]
		(l/membero head sup)
		(subseto tail sup)
	)
)
	
(l/defne disjointo [excl sup]
	([() _])
	([[head . tail] _]
		(l/nafc l/membero head sup)
		(disjointo tail sup)
	)
)
	
(defn get-possible-forms
	[phonemes-java pos-features-java neg-features-java]
	(let [phonemes-map (into {} (map (fn [[k v]] [k (seq v)]) phonemes-java))
		pos-features-list (or (seq pos-features-java) ())
		neg-features-list (or (seq neg-features-java) ())]
		(l/run* [q]
			(l/fresh [phoneme-name phoneme-features]
				(l/membero [phoneme-name phoneme-features] (seq phonemes-map))
				(subseto pos-features-list phoneme-features)
				(disjointo neg-features-list phoneme-features)
				(l/== q phoneme-name)
			)
		)
	)
)