(ns aoc.algorithms.linear-algebra
  "Exact-rational sparse linear algebra utilities."
  (:require [hyperfiddle.rcf :as rcf]))

(set! *warn-on-reflection* true)

(defn- rhs-zero? [rhs] (if (vector? rhs) (every? zero? rhs) (zero? rhs)))

(defn- rhs-div
  [rhs divisor]
  (if (vector? rhs) (mapv #(/ % divisor) rhs) (/ rhs divisor)))

(defn- rhs-sub-scaled
  [r1 factor r2]
  (if (vector? r1)
    (mapv (fn [a b] (- a (* factor b))) r1 r2)
    (- r1 (* factor r2))))

(defn- strip-zeros
  [coeffs]
  (reduce-kv (fn [acc k v] (if (zero? v) (dissoc acc k) acc)) coeffs coeffs))

(defn- combine-coeffs
  [c1 factor c2 skip-var]
  (reduce-kv (fn [acc k v]
               (if (= k skip-var)
                 acc
                 (let [nv (- (get acc k 0) (* factor v))]
                   (if (zero? nv) (dissoc acc k) (assoc acc k nv)))))
             c1
             c2))

(defn- reduce-eq
  [eq pivots]
  (loop [{:keys [coeffs rhs], :as cur} (update eq :coeffs strip-zeros)]
    (if-let [hit (some #(when (contains? pivots %) %) (keys coeffs))]
      (let [factor (get coeffs hit)
            piv    (get pivots hit)]
        (recur {:coeffs (combine-coeffs (dissoc coeffs hit)
                                        factor
                                        (:coeffs piv)
                                        hit),
                :rhs    (rhs-sub-scaled rhs factor (:rhs piv))}))
      cur)))

(defn sparse-rref
  "Exact sparse Gauss-Jordan elimination over Clojure rationals.

   Each equation is a map `{:coeffs {var coeff, ...}, :rhs val-or-vec}` where
   `:rhs` is either a number (solving `Ax = b`) or a vector of numbers
   (solving multiple right-hand sides `AX = B` simultaneously).

   Optional `opts`:
   - `:defer-vars` — collection of variables to avoid pivoting on when other
     variables remain in the equation.

   Returns `{pivot-var {:coeffs {var coeff, ...}, :rhs val-or-vec}}` in
   reduced row echelon form. Throws `ex-info` if the system is inconsistent."
  ([equations] (sparse-rref equations nil))
  ([equations {:keys [defer-vars]}]
   (let [defer? (set defer-vars)]
     (loop [rem-eqs equations
            pivots  {}
            var->ps {}]
       (if-let [raw (first rem-eqs)]
         (let [{:keys [coeffs rhs]} (reduce-eq raw pivots)]
           (if (empty? coeffs)
             (if (rhs-zero? rhs)
               (recur (rest rem-eqs) pivots var->ps)
               (throw (ex-info "Inconsistent linear system" {:rhs rhs})))
             (let [pvar      (or (first (remove defer? (keys coeffs)))
                                 (first (keys coeffs)))
                   pval      (get coeffs pvar)
                   norm-c    (into {} (map (fn [[k v]] [k (/ v pval)])) coeffs)
                   norm      {:coeffs norm-c, :rhs (rhs-div rhs pval)}
                   [pivots' var->ps']
                     (reduce
                       (fn [[ps idx] ov]
                         (let [{:keys [coeffs rhs]} (get ps ov)]
                           (if-let [f (get coeffs pvar)]
                             (let [new-c  (combine-coeffs (dissoc coeffs pvar)
                                                          f
                                                          norm-c
                                                          pvar)
                                   old-ks (set (keys coeffs))
                                   new-ks (set (keys new-c))
                                   idx1   (reduce #(update %1 %2 disj ov)
                                            idx
                                            (remove new-ks old-ks))
                                   idx2   (reduce
                                            #(update %1 %2 (fnil conj #{}) ov)
                                            idx1
                                            (remove old-ks new-ks))]
                               [(assoc ps
                                  ov {:coeffs new-c,
                                      :rhs    (rhs-sub-scaled rhs
                                                              f
                                                              (:rhs norm))})
                                idx2])
                             [ps idx])))
                       [pivots var->ps]
                       (get var->ps pvar))
                   pivots''  (assoc pivots' pvar norm)
                   var->ps'' (reduce (fn [idx k]
                                       (if (= k pvar)
                                         idx
                                         (update idx k (fnil conj #{}) pvar)))
                               var->ps'
                               (keys norm-c))]
               (recur (rest rem-eqs) pivots'' var->ps''))))
         pivots)))))

(defn solved-values
  "Extracts `{var rhs}` for every variable uniquely determined in an RREF
   pivot map returned by `sparse-rref`."
  [pivots]
  (reduce-kv (fn [acc pvar {:keys [coeffs rhs]}]
               (if (= 1 (count coeffs)) (assoc acc pvar rhs) acc))
             {}
             pivots))

(defn solve-system
  "Convenience wrapper: runs `sparse-rref` and returns `solved-values`."
  ([equations] (solved-values (sparse-rref equations)))
  ([equations opts] (solved-values (sparse-rref equations opts))))

;!zprint {:format :off}
(rcf/enable! false)
(rcf/tests
 "Scalar RHS: 2x + y = 5, x - y = 1 => x = 2, y = 1"
 (solve-system [{:coeffs {:x 2, :y 1}, :rhs 5}
                {:coeffs {:x 1, :y -1}, :rhs 1}])
 := {:x 2, :y 1}

 "Exact rational solution: 3x + 2y = 1, x - y = 1 => x = 3/5, y = -2/5"
 (solve-system [{:coeffs {:x 3, :y 2}, :rhs 1}
                {:coeffs {:x 1, :y -1}, :rhs 1}])
 := {:x 3/5, :y -2/5}

 "Multi-RHS (2D coordinates simultaneously)"
 (solve-system [{:coeffs {"A" 1}, :rhs [10 20]}
                {:coeffs {"B" 1, "A" -1}, :rhs [5 -4]}
                {:coeffs {"M" 2, "A" -1, "B" -1}, :rhs [0 0]}])
 := {"A" [10 20], "B" [15 16], "M" [25/2 18]}

 "Underdetermined system returns only uniquely determined variables"
 (solve-system [{:coeffs {:x 1, :y 1}, :rhs 10}
                {:coeffs {:z 2}, :rhs 8}]
               {:defer-vars [:z]})
 := {:z 4}

 "Redundant equations are ignored"
 (solve-system [{:coeffs {:x 1, :y 1}, :rhs 3}
                {:coeffs {:x 2, :y 2}, :rhs 6}
                {:coeffs {:x 1}, :rhs 1}])
 := {:x 1, :y 2}

 "Inconsistent system throws ex-info"
 (try (sparse-rref [{:coeffs {:x 1}, :rhs 1}
                    {:coeffs {:x 1}, :rhs 2}])
      :no-throw
      (catch clojure.lang.ExceptionInfo _ :inconsistent))
 := :inconsistent)
