package com.medicstrong.app

import android.os.Bundle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private enum class Destination(val label: String) { HOME("Home"), ATLAS("Atlas"), TUTOR("Socratic AI"), STUDY("Study") }
private data class Question(val subject:String,val topic:String,val prompt:String,val options:List<String>,val answer:Int,val explanation:String)
private val questions = listOf(
 Question("Anatomy","Brachial plexus","Which roots usually contribute to the brachial plexus?",listOf("C1–C4","C5–T1","T2–T6","C3–C7"),1,"The brachial plexus is formed principally by the anterior rami of C5–T1."),
 Question("Anatomy","Axillary nerve","A fracture of the surgical neck of the humerus most directly endangers which nerve?",listOf("Radial","Ulnar","Axillary","Median"),2,"The axillary nerve winds around the surgical neck with the posterior circumflex humeral vessels."),
 Question("Anatomy","Axillary artery","Which artery is the usual branch of the first part of the axillary artery?",listOf("Lateral thoracic","Superior thoracic","Subscapular","Thoracoacromial"),1,"The superior thoracic artery is the usual branch of the first part."),
 Question("Anatomy","Cubital fossa","Which structure forms the lateral boundary of the cubital fossa?",listOf("Pronator teres","Brachioradialis","Biceps brachii","Flexor carpi ulnaris"),1,"Brachioradialis forms the lateral boundary; pronator teres forms the medial boundary."),
 Question("Anatomy","Rotator cuff","Which of the following is NOT a rotator cuff muscle?",listOf("Supraspinatus","Infraspinatus","Teres minor","Teres major"),3,"The rotator cuff comprises supraspinatus, infraspinatus, teres minor and subscapularis (SITS)."),
 Question("Physiology","Cardiac cycle","The first heart sound (S1) is primarily associated with closure of which valves?",listOf("Aortic and pulmonary","Mitral and tricuspid","Mitral and aortic","Tricuspid and pulmonary"),1,"S1 is associated with closure of the atrioventricular valves at the start of ventricular systole."),
 Question("Physiology","Cardiac output","Cardiac output is calculated as:",listOf("Heart rate × stroke volume","Blood pressure × heart rate","Stroke volume ÷ heart rate","Venous return ÷ heart rate"),0,"Cardiac output equals heart rate multiplied by stroke volume."),
 Question("Physiology","Membrane transport","The Na⁺/K⁺-ATPase transports, per ATP hydrolysed:",listOf("2 Na⁺ out and 3 K⁺ in","3 Na⁺ out and 2 K⁺ in","3 Na⁺ in and 2 K⁺ out","Equal Na⁺ and K⁺ in both directions"),1,"The pump moves three sodium ions out and two potassium ions into the cell per ATP."),
 Question("Medical Biochemistry","Glycolysis","Which enzyme catalyses the committed, major regulatory step of glycolysis?",listOf("Hexokinase","Phosphofructokinase-1","Aldolase","Pyruvate kinase"),1,"PFK-1 catalyses the major committed regulatory step of glycolysis."),
 Question("Medical Biochemistry","Enzyme inhibition","A pure noncompetitive inhibitor classically causes which change?",listOf("Increased Vmax with unchanged Km","Decreased Vmax with unchanged Km","Unchanged Vmax with increased Km","Increased Km and increased Vmax"),1,"Pure noncompetitive inhibition reduces Vmax while Km remains unchanged."),
 Question("Medical Biochemistry","Protein metabolism","Which amino acid is exclusively ketogenic?",listOf("Alanine","Leucine","Aspartate","Serine"),1,"Leucine and lysine are exclusively ketogenic amino acids.")
)
private data class AtlasEntry(val name:String,val layer:String,val view:String,val detail:String)
private val atlasEntries = listOf(
 AtlasEntry("Biceps brachii","Muscle","Anterior","Long and short heads arise from the scapula; inserts on the radial tuberosity and bicipital aponeurosis. Flexes the elbow and supinates the forearm."),
 AtlasEntry("Brachialis","Muscle","Anterior","Deep to biceps; a primary elbow flexor in all forearm positions. Inserts on the ulnar tuberosity and coronoid process."),
 AtlasEntry("Triceps brachii","Muscle","Posterior","Long, lateral and medial heads insert on the olecranon and extend the elbow. Supplied by the radial nerve."),
 AtlasEntry("Deltoid","Muscle","Both","Arises from the lateral clavicle, acromion and spine of scapula; inserts on the deltoid tuberosity. Main abductor after the initial 15 degrees."),
 AtlasEntry("Supraspinatus","Muscle","Posterior","Initiates abduction and stabilises the humeral head; supplied by the suprascapular nerve."),
 AtlasEntry("Infraspinatus","Muscle","Posterior","Laterally rotates the arm; supplied by the suprascapular nerve. A rotator cuff muscle."),
 AtlasEntry("Teres minor","Muscle","Posterior","Laterally rotates and weakly adducts the arm; supplied by the axillary nerve."),
 AtlasEntry("Subscapularis","Muscle","Anterior","Medially rotates the arm; supplied by the upper and lower subscapular nerves."),
 AtlasEntry("Median nerve","Nerve","Both","Passes through the cubital fossa and carpal tunnel; supplies most forearm flexors and thenar muscles."),
 AtlasEntry("Ulnar nerve","Nerve","Posterior","Passes posterior to the medial epicondyle and through Guyon's canal; supplies most intrinsic hand muscles."),
 AtlasEntry("Radial nerve","Nerve","Posterior","Runs in the radial groove with profunda brachii artery; supplies posterior arm and forearm extensor compartments."),
 AtlasEntry("Brachial artery","Artery","Anterior","Continuation of the axillary artery at the inferior border of teres major; divides into radial and ulnar arteries in the cubital fossa."),
 AtlasEntry("Humerus","Bone","Both","The surgical neck is related to the axillary nerve; the radial groove is related to the radial nerve."),
 AtlasEntry("Radius","Bone","Both","Lateral forearm bone in anatomical position; rotates around the ulna during pronation and supination."),
 AtlasEntry("Ulna","Bone","Both","Medial forearm bone; the olecranon and trochlear notch form a major part of the elbow hinge."),
 AtlasEntry("Cubital fossa","Region","Anterior","Boundaries: brachioradialis laterally, pronator teres medially and a line between the epicondyles superiorly. Contents include biceps tendon, brachial artery and median nerve."),
 AtlasEntry("Carpal tunnel","Region","Anterior","Bounded by the carpal arch and flexor retinaculum; contains the median nerve and nine flexor tendons."),
 AtlasEntry("Axilla","Region","Both","A pyramidal space transmitting axillary vessels, brachial plexus cords and branches, and lymph nodes.")
)
class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); setContent { MedicStrongApp() } }
}
@Composable private fun MedicStrongApp() {
 var selected by remember { mutableStateOf(Destination.HOME) }
 Scaffold(containerColor=Color(0xFFF5F7FB),bottomBar={
  NavigationBar { Destination.entries.forEach { d ->
   val icon=when(d){Destination.HOME->Icons.Default.Home;Destination.ATLAS->Icons.Default.ViewInAr;Destination.TUTOR->Icons.Default.AutoAwesome;Destination.STUDY->Icons.Default.Book}
   NavigationBarItem(selected=selected==d,onClick={selected=d},icon={Icon(icon,contentDescription=d.label)},label={Text(d.label)})
  } }
 }) { padding ->
  when(selected) {
   Destination.HOME -> HomeScreen(padding){selected=it}
   Destination.ATLAS -> AtlasScreen(padding)
   Destination.TUTOR -> SocraticTutorScreen(padding)
   Destination.STUDY -> StudyScreen(padding)
  }
 }
}
@Composable private fun HomeScreen(padding:PaddingValues,navigate:(Destination)->Unit) {
 Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
  Text("MEDICSTRONG",color=Color(0xFF102A56),style=MaterialTheme.typography.labelLarge)
  Text("Learn medicine with confidence.",style=MaterialTheme.typography.headlineMedium,color=Color(0xFF102A56))
  Text("Your medical learning workspace.",color=Color(0xFF5E6878))
  Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF102A56))) { Column(Modifier.padding(20.dp)) { Text("Build strong medical foundations",color=Color.White,style=MaterialTheme.typography.titleLarge);Spacer(Modifier.height(8.dp));Text("Anatomy • Physiology • Medical Biochemistry",color=Color.White) } }
  Text("Learning tools",style=MaterialTheme.typography.titleLarge,color=Color(0xFF102A56))
  FeatureCard("Anatomy structure explorer","Browse the current upper-limb structure catalogue","Open atlas"){navigate(Destination.ATLAS)}
  FeatureCard("Socratic AI","Guided learning assistant — connection pending","Open AI"){navigate(Destination.TUTOR)}
  FeatureCard("Study & CBT","Review core notes and practise questions","Start studying"){navigate(Destination.STUDY)}
 }
}
@Composable private fun StudyScreen(padding:PaddingValues) {
 var subject by remember { mutableStateOf("Anatomy") }
 var started by remember { mutableStateOf(false) }
 var index by remember { mutableIntStateOf(0) }
 var chosen by remember { mutableIntStateOf(-1) }
 var score by remember { mutableIntStateOf(0) }
 var answered by remember { mutableStateOf(false) }
 val filtered=questions.filter{it.subject==subject}
 Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
  Text("Study centre",style=MaterialTheme.typography.headlineMedium,color=Color(0xFF102A56))
  Text("Choose a subject to revise and practise.")
  Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
   listOf("Anatomy","Physiology","Medical Biochemistry").forEach { s ->
    FilterChip(selected=subject==s,onClick={subject=s;started=false},label={Text(if(s=="Medical Biochemistry") "Biochemistry" else s)})
   }
  }
  if(!started) {
   val note=when(subject) {
    "Anatomy" -> """
BRAchIAL PLEXUS AND PERIPHERAL NERVES

1. OVERVIEW
The brachial plexus is the major nerve network supplying the upper limb. It is formed mainly by the anterior rami of C5, C6, C7, C8 and T1. Its fibres carry motor, sensory and sympathetic information. Variants include prefixed plexuses (often C4 contribution) and postfixed plexuses (often T2 contribution).

2. ORGANISATION
Remember: Roots → Trunks → Divisions → Cords → Branches.
• Roots: C5–T1; emerge between anterior and middle scalene muscles.
• Trunks: upper (C5–C6), middle (C7), lower (C8–T1), in the posterior triangle.
• Divisions: each trunk forms anterior and posterior divisions behind the clavicle. Anterior divisions generally supply flexor compartments; posterior divisions generally supply extensor compartments.
• Cords: lateral, medial and posterior, named in relation to the second part of the axillary artery.
• Terminal branches: musculocutaneous, median, ulnar, axillary and radial nerves.

3. TERMINAL NERVES
Musculocutaneous (C5–C7): pierces coracobrachialis; supplies coracobrachialis, biceps brachii and most of brachialis; continues as lateral cutaneous nerve of forearm. Injury weakens elbow flexion and supination and reduces lateral forearm sensation.
Axillary (C5–C6): passes through quadrangular space with posterior circumflex humeral artery; supplies deltoid and teres minor. Surgical-neck fracture or shoulder dislocation can injure it, causing weak abduction from about 15–90° and sensory loss over the regimental-badge area.
Radial (C5–T1): arises from posterior cord, passes through triangular interval and radial groove with profunda brachii artery; supplies posterior arm and forearm. Injury may cause wrist drop; proximal lesions may also weaken elbow extension.
Median (usually C6–T1): formed by lateral and medial roots, passes through cubital fossa and carpal tunnel. Supplies most forearm flexors and thenar muscles. Exceptions include flexor carpi ulnaris and medial half of flexor digitorum profundus. Carpal tunnel compression causes paraesthesia in lateral 3½ digits and thenar weakness; central palm sensation is often spared.
Ulnar (C8–T1): passes behind medial epicondyle, between heads of flexor carpi ulnaris and through Guyon canal. Supplies flexor carpi ulnaris, medial half of flexor digitorum profundus and most intrinsic hand muscles. Injury impairs finger abduction/adduction and pinch and may cause clawing.

4. CLINICAL LOCALISATION
• Erb-Duchenne palsy: upper trunk C5–C6 injury; weak shoulder abduction, lateral rotation and elbow flexion; classic waiter's-tip posture.
• Klumpke palsy: lower trunk C8–T1 injury; intrinsic hand weakness and clawing; possible Horner syndrome if T1 sympathetic fibres are affected.
• Long thoracic nerve injury: serratus anterior paralysis and medial scapular winging, especially on wall push.
• Radial groove lesion: wrist drop with variable sensory deficit on dorsum of hand.

5. EXAM APPROACH
For each nerve lesion state: mechanism and site, motor deficit, sensory territory, reflex changes where relevant, and structures spared. Distinguish root lesions from terminal nerve lesions by testing muscles supplied by different peripheral nerves that share a root.

HIGH-YIELD: Roots C5–T1; cords named around second part of axillary artery; axillary nerve supplies deltoid; radial nerve supplies extensors; median supplies most forearm flexors; ulnar supplies most intrinsic hand muscles.
""".trimIndent()
    "Physiology" -> """
CARDIAC CYCLE AND CARDIAC OUTPUT

1. DEFINITIONS
The cardiac cycle is the sequence of electrical and mechanical events in one heartbeat. At 75 beats/min it lasts about 0.8 seconds; tachycardia shortens diastole disproportionately.
Stroke volume (SV) = end-diastolic volume (EDV) − end-systolic volume (ESV).
Cardiac output (CO) = heart rate (HR) × stroke volume. Resting adult CO is approximately 5 L/min, with variation.
Ejection fraction (EF) = SV / EDV × 100%; normal left ventricular EF is commonly around 55–70%, depending on method and context.

2. PHASES AND VALVE EVENTS
Atrial systole: atria contract and complete ventricular filling. AV valves are open; semilunar valves are closed.
Isovolumetric ventricular contraction: ventricular pressure rises; mitral and tricuspid valves close (S1). All valves are closed, so volume stays constant.
Ventricular ejection: ventricular pressure exceeds aortic/pulmonary pressure; semilunar valves open and blood is ejected. Ventricular volume falls.
Isovolumetric relaxation: ventricles relax; aortic and pulmonary valves close (S2). All valves are closed; volume remains at ESV while pressure falls.
Ventricular filling: ventricular pressure falls below atrial pressure; AV valves open. Rapid filling is followed by diastasis, then the next atrial systole.

3. PRESSURE–VOLUME LOOP
The loop plots left ventricular pressure against volume. Isovolumetric contraction is the vertical rise; ejection moves left as volume falls; isovolumetric relaxation is the vertical fall; filling moves right. Loop width represents stroke volume; loop area approximates external stroke work.

4. DETERMINANTS OF CARDIAC OUTPUT
Preload: initial myocardial fibre stretch before contraction; related to end-diastolic volume and venous return. Within physiological limits, increased preload increases force and stroke volume through the Frank–Starling mechanism.
Afterload: load the ventricle must overcome to eject blood; related to arterial pressure and ventricular wall stress. Increased afterload tends to increase ESV and reduce SV acutely.
Contractility: intrinsic force generation at a given preload and afterload. Sympathetic beta-1 stimulation increases contractility, usually raising SV and EF and reducing ESV.
Heart rate: moderate increases can raise CO, but excessive tachycardia shortens filling time and may reduce SV and coronary perfusion.

5. AUTONOMIC REGULATION
Sympathetic beta-1 stimulation increases SA-node firing, AV conduction and myocardial contractility. Vagal parasympathetic activity slows SA-node firing and AV conduction, with stronger effects on atria than ventricles. Venous return is supported by blood volume, venous tone, skeletal-muscle pump and respiratory pump.

6. HEART SOUNDS AND CLINICAL LINKS
S1: mitral and tricuspid (AV) valve closure at the start of ventricular systole.
S2: aortic and pulmonary (semilunar) valve closure at the end of systole. Physiological splitting of S2 occurs during inspiration because pulmonary valve closure is delayed.
Reduced ventricular compliance impairs filling; hypertension increases left ventricular afterload; tachycardia can compromise filling and coronary perfusion.

HIGH-YIELD: CO = HR × SV; SV = EDV − ESV; S1 = AV closure; S2 = semilunar closure; preload = filling/stretch; afterload = ejection load; contractility = intrinsic inotropic state.
""".trimIndent()
    else -> """
GLYCOLYSIS, GLUCONEOGENESIS AND GLYCOGEN METABOLISM

1. GLYCOLYSIS
Glycolysis is a cytosolic pathway converting one glucose to two pyruvate molecules. When NAD+ must be regenerated without sufficient mitochondrial oxidation, pyruvate is reduced to lactate. Erythrocytes depend on glycolysis because they lack mitochondria.
Investment phase uses 2 ATP:
• Hexokinase (most tissues) or glucokinase (liver and pancreatic beta cells) converts glucose to glucose-6-phosphate. Hexokinase has a lower Km and is inhibited by G6P; glucokinase has a higher Km and is induced by insulin in liver.
• Phosphoglucose isomerase converts G6P to fructose-6-phosphate.
• PFK-1 converts fructose-6-phosphate to fructose-1,6-bisphosphate. This is the major committed regulatory step. ATP and citrate inhibit; AMP/ADP and fructose-2,6-bisphosphate activate.
• Aldolase splits the six-carbon sugar into two triose phosphates; triose phosphate isomerase interconverts them.
Payoff phase generates 4 ATP and 2 NADH:
• Glyceraldehyde-3-phosphate dehydrogenase generates NADH.
• Phosphoglycerate kinase and pyruvate kinase generate ATP by substrate-level phosphorylation.
Net yield: 2 ATP, 2 NADH and 2 pyruvate per glucose. Anaerobic conversion to lactate regenerates NAD+ and gives 2 ATP net.

2. PYRUVATE FATES
Pyruvate dehydrogenase converts pyruvate to acetyl-CoA in mitochondria, producing NADH and CO2; acetyl-CoA enters the citric acid cycle. Pyruvate carboxylase converts pyruvate to oxaloacetate using ATP and biotin; it is activated by acetyl-CoA and supports gluconeogenesis/anaplerosis.

3. GLUCONEOGENESIS
Glucose is synthesised from non-carbohydrate precursors, mainly in liver and, during prolonged fasting, kidney cortex. Precursors include lactate (Cori cycle), alanine and other glucogenic amino acids, glycerol and propionate. Even-chain fatty acids do not produce net glucose in humans.
Three irreversible glycolytic steps require bypasses:
• Pyruvate → oxaloacetate (pyruvate carboxylase; ATP, biotin), then oxaloacetate → phosphoenolpyruvate (PEP carboxykinase; GTP).
• Fructose-1,6-bisphosphate → fructose-6-phosphate (fructose-1,6-bisphosphatase); inhibited by AMP and fructose-2,6-bisphosphate, activated by citrate.
• Glucose-6-phosphate → glucose (glucose-6-phosphatase in liver and kidney; skeletal muscle lacks this enzyme).
Making one glucose from two pyruvate requires 4 ATP, 2 GTP and 2 NADH. Glucagon/fasting favour glucose production; insulin favours glycolysis and storage.

4. GLYCOGEN METABOLISM
Glycogenesis stores glucose as glycogen. G6P is converted to G1P, then UDP-glucose. Glycogen synthase extends alpha-1,4 chains; branching enzyme creates alpha-1,6 branches. Insulin favours glycogen synthesis.
Glycogenolysis: glycogen phosphorylase cleaves alpha-1,4 bonds to release G1P; debranching enzyme handles branch points; phosphoglucomutase converts G1P to G6P. Liver can release free glucose using glucose-6-phosphatase; skeletal muscle uses G6P locally for glycolysis. Glucagon acts on liver; adrenaline acts on liver and muscle.

5. CLINICAL CORRELATIONS
• Von Gierke disease (glucose-6-phosphatase deficiency): fasting hypoglycaemia, lactic acidosis, hyperuricaemia and hepatomegaly.
• McArdle disease (muscle glycogen phosphorylase deficiency): exercise intolerance, cramps and sometimes myoglobinuria.
• Pyruvate dehydrogenase deficiency: lactic acidosis and neurological impairment.
• Erythrocytes produce lactate; liver glycogen helps maintain blood glucose; muscle glycogen supports local contraction.

HIGH-YIELD: PFK-1 is the major committed regulatory step; gluconeogenesis bypasses three irreversible glycolytic reactions; skeletal muscle lacks glucose-6-phosphatase.
""".trimIndent()
   }
   Card(colors=CardDefaults.cardColors(containerColor=Color.White)){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text("Detailed MBBS notes",style=MaterialTheme.typography.titleLarge);Text(note,style=MaterialTheme.typography.bodyMedium);Text("Core teaching notes • Verify against your course texts",style=MaterialTheme.typography.labelSmall,color=Color(0xFF64748B))}}
   Text("${filtered.size} practice questions available",style=MaterialTheme.typography.titleMedium)
   Button(onClick={started=true;index=0;score=0;chosen=-1;answered=false},modifier=Modifier.fillMaxWidth()){Text("Start CBT practice")}
   Text("This starter set is a subset of the existing question bank, not the full bank.",style=MaterialTheme.typography.bodySmall,color=Color(0xFF64748B))
  } else if(index>=filtered.size) {
   Text("Practice complete",style=MaterialTheme.typography.headlineSmall,color=Color(0xFF102A56))
   Text("Your score: $score / ${filtered.size}",style=MaterialTheme.typography.titleLarge)
   Button(onClick={started=false}){Text("Back to study centre")}
  } else {
   val q=filtered[index]
   Text("Question ${index+1} of ${filtered.size} • $subject",style=MaterialTheme.typography.labelLarge,color=Color(0xFF64748B))
   LinearProgressIndicator(progress={ (index+1).toFloat()/filtered.size },modifier=Modifier.fillMaxWidth())
   Text(q.topic,style=MaterialTheme.typography.labelMedium,color=Color(0xFF64748B))
   Text(q.prompt,style=MaterialTheme.typography.titleLarge,color=Color(0xFF102A56))
   q.options.forEachIndexed { i,option ->
    val isChosen=chosen==i
    val isCorrect=answered && i==q.answer
    Card(colors=CardDefaults.cardColors(containerColor=if(isCorrect) Color(0xFFDDF4E5) else if(isChosen&&answered) Color(0xFFFFE5E5) else if(isChosen) Color(0xFFE5EDFF) else Color.White),modifier=Modifier.fillMaxWidth().clickable(enabled=!answered){chosen=i}) {
     Row(Modifier.fillMaxWidth().padding(12.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){RadioButton(selected=isChosen,onClick={if(!answered)chosen=i},enabled=!answered);Text(option,modifier=Modifier.weight(1f).padding(top=12.dp))}
    }
   }
   if(answered) Card(colors=CardDefaults.cardColors(containerColor=Color(0xFFEAF0F8))){Column(Modifier.padding(14.dp)){Text(if(chosen==q.answer)"Correct" else "Review this answer",style=MaterialTheme.typography.titleMedium);Text("Answer: ${q.options[q.answer]}");Text(q.explanation)}}
   Button(onClick={if(!answered){if(chosen==q.answer)score++;answered=true}else{index++;chosen=-1;answered=false}},enabled=chosen>=0,modifier=Modifier.fillMaxWidth()){Text(if(answered)"Next question" else "Check answer")}
  }
 }
}
@Composable private fun AtlasScreen(padding:PaddingValues) {
 var search by remember{mutableStateOf("")}
 var selected by remember{mutableStateOf<AtlasEntry?>(null)}
 val visible=atlasEntries.filter{it.name.contains(search,true)||it.layer.contains(search,true)}
 Column(Modifier.fillMaxSize().padding(padding).padding(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
  Text("Anatomy atlas",style=MaterialTheme.typography.headlineMedium,color=Color(0xFF102A56))
  Text("Upper-limb structure explorer")
  OutlinedTextField(search,{search=it},label={Text("Search structures")},modifier=Modifier.fillMaxWidth(),singleLine=true)
  Text("${visible.size} structures • muscles, nerves, vessels, bones and regions",style=MaterialTheme.typography.labelMedium)
  selected?.let { entry -> Card(colors=CardDefaults.cardColors(containerColor=Color.White)){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){Text(entry.name,style=MaterialTheme.typography.titleLarge,color=Color(0xFF102A56));Text("${entry.layer} • ${entry.view} view",style=MaterialTheme.typography.labelMedium);Text(entry.detail);TextButton(onClick={selected=null}){Text("Close details")}}} }
  Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)) {
   visible.forEach { entry -> Card(colors=CardDefaults.cardColors(containerColor=Color.White),modifier=Modifier.fillMaxWidth().clickable{selected=entry}){Row(Modifier.fillMaxWidth().padding(14.dp),horizontalArrangement=Arrangement.SpaceBetween){Column(Modifier.weight(1f)){Text(entry.name,style=MaterialTheme.typography.titleMedium);Text("${entry.layer} • ${entry.view}",style=MaterialTheme.typography.bodySmall,color=Color(0xFF64748B))};Text("View",color=Color(0xFF2459A6))}} }
  }
  Text("This is a searchable text catalogue, not the promised interactive 3D model. The 3D renderer and licensed model assets still need to be added.",style=MaterialTheme.typography.bodySmall,color=Color(0xFF8A4B16))
 }
}
private data class ChatMessage(val text:String,val fromUser:Boolean)

@Composable private fun SocraticTutorScreen(padding:PaddingValues) {
 var prompt by remember { mutableStateOf("") }
 var messages by remember { mutableStateOf(listOf(ChatMessage("Hello! I’m your MedicStrong Socratic Tutor. Ask me about Anatomy, Physiology or Medical Biochemistry. I’ll guide you step by step.",false))) }
 var loading by remember { mutableStateOf(false) }
 var error by remember { mutableStateOf<String?>(null) }
 val scope=rememberCoroutineScope()
 Column(Modifier.fillMaxSize().padding(padding).padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
  Text("Socratic AI",style=MaterialTheme.typography.headlineMedium,color=Color(0xFF102A56))
  Text("A guided medical learning assistant",color=Color(0xFF64748B))
  Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)) {
   messages.forEach { message ->
    Row(Modifier.fillMaxWidth(),horizontalArrangement=if(message.fromUser) Arrangement.End else Arrangement.Start) {
     Card(colors=CardDefaults.cardColors(containerColor=if(message.fromUser) Color(0xFFE5EDFF) else Color.White),modifier=Modifier.fillMaxWidth(0.92f)) {
      Text(message.text,modifier=Modifier.padding(14.dp),color=Color(0xFF17243A))
     }
    }
   }
   if(loading) { Text("MedicStrong is thinking…",color=Color(0xFF64748B),style=MaterialTheme.typography.bodySmall) }
   error?.let { Text(it,color=Color(0xFFB42318),style=MaterialTheme.typography.bodySmall) }
  }
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
   OutlinedTextField(value=prompt,onValueChange={prompt=it},modifier=Modifier.weight(1f),label={Text("Ask a medical question")},enabled=!loading,maxLines=3)
   Button(enabled=!loading && prompt.isNotBlank(),onClick={
    val question=prompt.trim()
    prompt=""
    messages=messages+ChatMessage(question,true)
    error=null
    loading=true
    scope.launch {
     try {
      val answer=withContext(Dispatchers.IO) {
       val connection=(URL("https://medicstrong-2-0.vercel.app/api/socratic").openConnection() as HttpURLConnection)
       connection.requestMethod="POST"
       connection.connectTimeout=12000
       connection.readTimeout=35000
       connection.doOutput=true
       connection.setRequestProperty("Content-Type","application/json")
       try {
        connection.outputStream.use { it.write(JSONObject().put("prompt",question).toString().toByteArray(Charsets.UTF_8)) }
        val status=connection.responseCode
        val stream=if(status in 200..299) connection.inputStream else connection.errorStream
        val body=stream?.bufferedReader()?.use{it.readText()} ?: "{}"
        val json=JSONObject(body)
        if(status !in 200..299) throw IllegalStateException(json.optString("error","AI request failed (HTTP $status)."))
        json.optString("answer").takeIf{it.isNotBlank()} ?: throw IllegalStateException("The AI returned an empty answer.")
       } finally { connection.disconnect() }
      }
      messages=messages+ChatMessage(answer,false)
     } catch(e:Exception) {
      error=e.message ?: "Could not reach MedicStrong AI. Check your connection and try again."
     } finally { loading=false }
    }
   }) { Text("Send") }
  }
  Text("Educational use only. AI answers can contain errors; verify important facts with trusted learning resources.",style=MaterialTheme.typography.bodySmall,color=Color(0xFF64748B))
 }
}
@Composable private fun FeatureCard(title:String,description:String,action:String,onClick:()->Unit) {
 Card(colors=CardDefaults.cardColors(containerColor=Color.White),modifier=Modifier.fillMaxWidth().clickable(onClick=onClick)){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){Text(title,style=MaterialTheme.typography.titleMedium,color=Color(0xFF102A56));Text(description,color=Color(0xFF5E6878),style=MaterialTheme.typography.bodyMedium);Text(action,color=Color(0xFF2459A6),style=MaterialTheme.typography.labelLarge)}}
}
