Den originale Boid-klasse håndterede både tilstand og selve adfærden. For at gøre systemet mere udvidbart flyttede jeg al adfærdslogik ud i en ny klasse:
FlockBehavior implements BehaviorStrategy.
Boid refererer nu kun til et BehaviorStrategy-objekt og kan derfor skifte adfærd uden ændringer i selve Boid-klassen. Denne refaktorering adskiller “state” fra “behavior” og gør logikken nemmere at arbejde med og tilpasse til nye strategier.

Jeg har også implementeret en ny klasse, AvoidanceBehavior.
Den udvider den normale flocking-adfærd ved at tilføje en ekstra undvigelseskraft mellem boids, så de holder større afstand til hinanden i tætte situationer, i stedet for kun at følge den normale floklogik. Selve undvigelsen beregnes i metoden calculateNeighborAvoidance, som udregner en ekstra kraft, når en boid kommer for tæt på sine naboer.

For at gøre det nemmere at se forskellen i simulationen introducerede jeg også forskellige boid-typer med deres egne farver, størrelser og hastighedsmønstre. Det giver en tydelig visuel differentiering og gør det lettere at se, hvilke boids der bruger avoidance-adfærd, og hvordan deres bevægelser adskiller sig fra de andre. De tre typer jeg har implementeret er:

STANDARD(Color.WHITE, 10),
AVOIDANCE(Color.YELLOW, 20),
BIG(Color.RED, 14);


Jeg skulle desuden undersøge, hvordan de forskellige spatial datastrukturer skalerer, når antallet af boids stiger. I min benchmark-klasse opsatte jeg derfor tests med både warmup-iterationer og gennemsnitsberegning for at sikre stabile og pålidelige resultater. Jeg brugte også ChatGPT som hjælp til at strukturere selve benchmark-metodikken, hvilket gav mig en bedre forståelse af, hvorfor korrekt opsætning er vigtig.

Resultaterne viste tydeligt forskellen mellem de fire tilgange. NaiveSpatialIndex blev markant langsommere allerede omkring 500 boids, hvilket bekræfter dens O(n²)-kompleksitet. QuadTree og KD-Tree skalerede langt bedre og mere stabilt, mens Spatial Hashing nogle gange var hurtigst, især når boids var jævnt fordelt. Det var interessant at se, hvordan teorien om datastrukturernes kompleksitet blev afspejlet direkte i praksis. Benchmarken gjorde det tydeligt, at valget af datastruktur har stor betydning for, hvor stor og flydende en simulation man kan køre.

Her er et uddrag af mine resultater:

=== ADVANCED BOIDS SPATIAL INDEX MICROBENCH ===
Neighbor radius: 60.0
Iterations per trial: 300
Warmup iterations: 80
Trials: 5
--------------------------------------------

=== Testing 100 boids ===
Naive O(n²)           avg = 0.0816 ms   stddev = 0.0128
KD-Tree               avg = 0.0911 ms   stddev = 0.0062
QuadTree              avg = 0.0228 ms   stddev = 0.0094
Spatial Hashing       avg = 0.2246 ms   stddev = 0.0619

=== Testing 300 boids ===
Naive O(n²)           avg = 0.6071 ms   stddev = 0.0503
KD-Tree               avg = 0.1348 ms   stddev = 0.0156
QuadTree              avg = 0.0212 ms   stddev = 0.0024
Spatial Hashing       avg = 2.7139 ms   stddev = 1.9443

=== Testing 600 boids ===
Naive O(n²)           avg = 2.2872 ms   stddev = 0.0671
KD-Tree               avg = 0.3014 ms   stddev = 0.0210
QuadTree              avg = 0.0361 ms   stddev = 0.0030