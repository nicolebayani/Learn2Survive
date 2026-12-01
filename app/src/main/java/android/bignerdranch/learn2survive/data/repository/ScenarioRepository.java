package android.bignerdranch.learn2survive.data.repository;

import android.bignerdranch.learn2survive.domain.model.DisasterCondition;
import android.bignerdranch.learn2survive.domain.model.DisasterSimulationType;
import android.bignerdranch.learn2survive.domain.model.EmergencySupply;
import android.bignerdranch.learn2survive.domain.model.ImmersiveScenario;
import android.bignerdranch.learn2survive.domain.model.ScenarioPhase;
import android.bignerdranch.learn2survive.domain.model.ScenarioStep;
import android.bignerdranch.learn2survive.domain.model.ScenarioStepChoice;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository for loading scenario definitions.
 * Currently loads from local definitions but structured for future Firestore integration.
 */
public class ScenarioRepository {
    private static ScenarioRepository instance;
    private Map<String, ImmersiveScenario> scenarioCache;

    private ScenarioRepository() {
        this.scenarioCache = new HashMap<>();
        try {
            initializeScenarios();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize scenarios: " + e.getMessage(), e);
        }
    }

    public static synchronized ScenarioRepository getInstance() {
        if (instance == null) {
            instance = new ScenarioRepository();
        }
        return instance;
    }

    /**
     * Get a scenario by ID.
     * @param scenarioId The scenario ID
     * @return The scenario, or null if not found
     */
    public ImmersiveScenario getScenario(String scenarioId) {
        return scenarioCache.get(scenarioId);
    }

    /**
     * Get all available scenarios.
     * @return List of all scenarios
     */
    public List<ImmersiveScenario> getAllScenarios() {
        return new ArrayList<>(scenarioCache.values());
    }

    /**
     * Initialize scenarios with local definitions.
     * In the future, this can be replaced with Firestore loading.
     */
    private void initializeScenarios() {
        try {
            ImmersiveScenario earthquake = createEarthquakeScenario();
            scenarioCache.put("earthquake_first_60_seconds", earthquake);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create earthquake scenario: " + e.getMessage(), e);
        }

        try {
            ImmersiveScenario typhoon = createTyphoonScenario();
            scenarioCache.put("typhoon_safe_choice", typhoon);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create typhoon scenario: " + e.getMessage(), e);
        }

        try {
            ImmersiveScenario flood = createFloodScenario();
            scenarioCache.put("flood_rising_decisions", flood);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create flood scenario: " + e.getMessage(), e);
        }

        try {
            ImmersiveScenario fire = createFireScenario();
            scenarioCache.put("fire_safe_way", fire);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create fire scenario: " + e.getMessage(), e);
        }
    }

    private ImmersiveScenario createEarthquakeScenario() {
        ImmersiveScenario scenario = new ImmersiveScenario();
        scenario.setId("earthquake_first_60_seconds");
        scenario.setType(DisasterSimulationType.EARTHQUAKE);
        scenario.setTitle("EARTHQUAKE: THE FIRST 60 SECONDS");
        scenario.setDescription("Experience the critical first minute of an earthquake and learn the correct survival actions to stay safe.");
        scenario.setWarningMessage("⚠️ EARTHQUAKE WARNING: A strong earthquake has started in your area. DROP, COVER, and HOLD ON!");
        scenario.setWarningAnimationUrl("earthquake_warning.json");
        scenario.setWarningSoundUrl("earthquake_alert.mp3");
        scenario.setImageUrl("https://example.com/earthquake_scene.jpg");
        scenario.setMaxSuppliesAllowed(8);
        scenario.setTotalTimeLimitSeconds(300);
        scenario.setXpReward(100);
        scenario.setCoinReward(50);
        scenario.setDifficulty(2);
        scenario.setUnlocked(true);

        // Create available supplies
        List<EmergencySupply> supplies = createEarthquakeSupplies();
        scenario.setAvailableSupplies(supplies);

        // Create scenario steps
        createEarthquakeSteps(scenario);

        return scenario;
    }

    private List<EmergencySupply> createEarthquakeSupplies() {
        List<EmergencySupply> supplies = new ArrayList<>();

        supplies.add(new EmergencySupply("1", "Flashlight", "Essential for seeing in dark conditions", "", 1, 10, true, "Lighting"));
        supplies.add(new EmergencySupply("2", "First Aid Kit", "Critical for treating injuries", "", 2, 10, true, "Medical"));
        supplies.add(new EmergencySupply("3", "Water Bottle", "Stay hydrated", "", 1, 9, true, "Food & Water"));
        supplies.add(new EmergencySupply("4", "Whistle", "Signal for help", "", 0, 8, true, "Signaling"));
        supplies.add(new EmergencySupply("5", "Dust Mask", "Protection from dust", "", 0, 7, true, "Protection"));
        supplies.add(new EmergencySupply("6", "Emergency Blanket", "Protection from elements", "", 1, 6, false, "Shelter"));
        supplies.add(new EmergencySupply("7", "Radio", "Emergency broadcasts", "", 1, 5, false, "Communication"));
        supplies.add(new EmergencySupply("8", "Phone Charger", "Keep phone powered", "", 1, 5, false, "Communication"));
        supplies.add(new EmergencySupply("9", "Power Bank", "Backup power", "", 1, 4, false, "Communication"));
        supplies.add(new EmergencySupply("10", "Important Documents", "ID and medical info", "", 0, 3, false, "Documents"));
        supplies.add(new EmergencySupply("11", "Laptop", "Not essential - heavy", "", 3, -5, false, "Electronics"));
        supplies.add(new EmergencySupply("12", "Umbrella", "Not useful", "", 1, -3, false, "Protection"));
        supplies.add(new EmergencySupply("13", "Jewelry Box", "Valuable but not essential", "", 2, -4, false, "Personal"));
        supplies.add(new EmergencySupply("14", "Gaming Console", "Completely unnecessary", "", 2, -5, false, "Electronics"));

        return supplies;
    }

    private void createEarthquakeSteps(ImmersiveScenario scenario) {
        // Step 1: DISASTER WARNING
        ScenarioStep warningStep = new ScenarioStep();
        warningStep.setId("step_warning");
        warningStep.setPhase(ScenarioPhase.WARNING);
        warningStep.setTitle("⚠️ EARTHQUAKE WARNING");
        warningStep.setDescription("LOCATION: You are in your home office on the second floor of a 3-story residential building.\n\nSITUATION: The ground suddenly begins to shake violently. Books fall from shelves, furniture slides across the floor, and you can hear glass breaking nearby. The shaking is rapidly intensifying.\n\nSAFETY NOTE: During an earthquake, the first 60 seconds are critical. Your immediate action determines your safety.");
        warningStep.setAnimationUrl("earthquake_shaking.json");
        warningStep.setSoundUrl("earthquake_rumble.mp3");
        warningStep.setTimeLimitSeconds(8);
        
        ScenarioStepChoice startChoice = new ScenarioStepChoice();
        startChoice.setId("choice_start");
        startChoice.setText("I'm ready to start");
        startChoice.setCorrect(true);
        startChoice.setNextStepId("step_situation");
        warningStep.addChoice(startChoice);
        
        scenario.addStep(warningStep);
        scenario.setFirstStepId("step_warning");

        // Step 2: EVALUATE THE SITUATION
        ScenarioStep situationStep = new ScenarioStep();
        situationStep.setId("step_situation");
        situationStep.setPhase(ScenarioPhase.SITUATION_EVALUATION);
        situationStep.setTitle("What should you do NOW?");
        situationStep.setDescription("HAZARDS IDENTIFIED:\n• Heavy cabinet teetering directly above you\n• Floor is buckling, creating trip hazards\n• Picture frames falling from walls\n• Ceiling tiles beginning to crack\n• Exit door is 15 feet to your left\n• Large sturdy desk is 5 feet in front of you\n\nTIME: You have less than 10 seconds before the shaking intensifies further.\n\nQUESTION: What is your immediate protective action?");
        
        ScenarioStepChoice choice1 = new ScenarioStepChoice();
        choice1.setId("choice_drop_cover");
        choice1.setText("DROP, COVER, and HOLD ON under the sturdy desk");
        choice1.setDescription("Get under the desk immediately, cover your head and neck, hold on firmly");
        choice1.setCorrect(true);
        choice1.setExplanation("✓ CORRECT! DROP, COVER, and HOLD ON is the standard earthquake safety procedure. This protects you from falling objects and debris. The desk provides overhead protection.");
        choice1.setHealthImpact(0);
        choice1.setNextStepId("step_supplies");
        
        ScenarioStepChoice choice2 = new ScenarioStepChoice();
        choice2.setId("choice_run_outside");
        choice2.setText("RUN outside immediately to get away");
        choice2.setDescription("Try to get outside as fast as possible through the exit");
        choice2.setCorrect(false);
        choice2.setExplanation("✗ INCORRECT! Running during shaking is extremely dangerous. Falling debris, glass, and collapsing structures pose severe injury risks. You cannot move faster than the ground beneath you.");
        choice2.setHealthImpact(-35);
        choice2.setNextStepId("step_supplies");
        
        ScenarioStepChoice choice3 = new ScenarioStepChoice();
        choice3.setId("choice_grab_bag");
        choice3.setText("GRAB your emergency bag and head for the door");
        choice3.setDescription("Quickly grab your emergency supplies and evacuate");
        choice3.setCorrect(false);
        choice3.setExplanation("✗ INCORRECT! Doorways are not safer than other areas in modern buildings. Taking time to grab supplies when you need immediate protection risks injury from falling objects.");
        choice3.setHealthImpact(-25);
        choice3.setNextStepId("step_supplies");
        
        situationStep.addChoice(choice1);
        situationStep.addChoice(choice2);
        situationStep.addChoice(choice3);
        
        scenario.addStep(situationStep);

        // Step 3: SELECT EMERGENCY SUPPLIES
        ScenarioStep suppliesStep = new ScenarioStep();
        suppliesStep.setId("step_supplies");
        suppliesStep.setPhase(ScenarioPhase.SUPPLIES_SELECTION);
        suppliesStep.setTitle("Select Emergency Supplies");
        suppliesStep.setDescription("The shaking has stopped but aftershocks are possible. You have a short window to grab supplies before evacuating.\n\nINSTRUCTIONS: Select up to 8 items from the available supplies. Consider weight, importance, and essentiality.\n\nHINT: Some items are essential for survival, some are useful but not critical, and some could actually slow you down or be dangerous.");
        suppliesStep.setRequiresSupplies(true);
        suppliesStep.setMaxSuppliesAllowed(8);
        suppliesStep.setTimeLimitSeconds(45);
        
        // No choices for supplies step - handled by selectSupplies method
        // After supplies are selected, advance to evacuation
        suppliesStep.setTerminal(false);
        
        scenario.addStep(suppliesStep);

        // Step 4: CHOOSE EVACUATION ACTIONS
        ScenarioStep evacuationStep = new ScenarioStep();
        evacuationStep.setId("step_evacuation");
        evacuationStep.setPhase(ScenarioPhase.EVACUATION_ACTIONS);
        evacuationStep.setTitle("Evacuation Decision");
        evacuationStep.setDescription("BUILDING ASSESSMENT:\n• Visible cracks in load-bearing walls\n• Some ceiling tiles collapsed\n• Light fixtures swinging dangerously\n• Stairs to your left appear usable but have debris\n• Elevator to your right (not recommended during/after earthquakes)\n• Main exit leads to open area 3 blocks away\n• Windows showing damaged exterior\n\nGOAL: Reach the designated safe zone outside, away from buildings and power lines.\n\nQUESTION: How will you evacuate?");
        
        ScenarioStepChoice evacChoice1 = new ScenarioStepChoice();
        evacChoice1.setId("evac_stairs");
        evacChoice1.setText("Take the stairs carefully, watching for debris");
        evacChoice1.setDescription("Use stairs, move slowly, avoid falling debris, hold railings");
        evacChoice1.setCorrect(true);
        evacChoice1.setExplanation("✓ CORRECT! Stairs are the safest evacuation route during and after earthquakes. Elevators can fail or trap you. Moving carefully prevents injury from debris.");
        evacChoice1.setHealthImpact(0);
        evacChoice1.setNextStepId("step_conditions");
        
        ScenarioStepChoice evacChoice2 = new ScenarioStepChoice();
        evacChoice2.setId("evac_elevator");
        evacChoice2.setText("Use the elevator to reach ground floor quickly");
        evacChoice2.setDescription("Take elevator for speed to ground floor");
        evacChoice2.setCorrect(false);
        evacChoice2.setExplanation("✗ INCORRECT! Elevators are extremely dangerous during and after earthquakes. Power failure can trap you, the shaft can collapse, and doors may not open. Always use stairs.");
        evacChoice2.setHealthImpact(-45);
        evacChoice2.setNextStepId("step_conditions");
        
        ScenarioStepChoice evacChoice3 = new ScenarioStepChoice();
        evacChoice3.setId("evac_wait");
        evacChoice3.setText("Wait inside until officials confirm it's safe");
        evacChoice3.setDescription("Stay put and wait for emergency responders");
        evacChoice3.setCorrect(false);
        evacChoice3.setExplanation("✗ INCORRECT! After shaking stops, you should evacuate to an open area away from buildings. Staying inside risks injury from aftershocks and structural collapse. Move quickly but carefully.");
        evacChoice3.setHealthImpact(-25);
        evacChoice3.setNextStepId("step_conditions");
        
        evacuationStep.addChoice(evacChoice1);
        evacuationStep.addChoice(evacChoice2);
        evacuationStep.addChoice(evacChoice3);
        
        scenario.addStep(evacuationStep);

        // Step 5: FACE CHANGING CONDITIONS
        ScenarioStep conditionsStep = new ScenarioStep();
        conditionsStep.setId("step_conditions");
        conditionsStep.setPhase(ScenarioPhase.CHANGING_CONDITIONS);
        conditionsStep.setTitle("⚠️ AFTERSHOCK WARNING!");
        conditionsStep.setDescription("CONDITION UPDATE: A strong aftershock is beginning.\n\nNEW HAZARDS:\n• Intense shaking resuming\n• More ceiling debris falling\n• Some evacuation paths now blocked\n• Structural groaning sounds from above\n• Dust cloud limiting visibility\n\nTIME CRITICAL: You must decide how to respond while aftershock continues.\n\nOBJECTIVE: Continue to the safe zone while adapting to changing conditions.");
        conditionsStep.setAnimationUrl("aftershock.json");
        conditionsStep.setSoundUrl("aftershock_sound.mp3");
        
        // Introduce a new condition
        DisasterCondition aftershockCondition = new DisasterCondition();
        aftershockCondition.setId("aftershock");
        aftershockCondition.setDescription("Strong aftershock causing additional falling debris and blocked paths");
        aftershockCondition.setSeverity("HIGH");
        aftershockCondition.setTimeToImpact(0);
        aftershockCondition.setEffectOnPlayer("Limited visibility, blocked paths, falling debris risk");
        aftershockCondition.setRecommendedAction("Stay low, protect head, move carefully to alternate route");
        aftershockCondition.setLifeThreatening(true);
        conditionsStep.addCondition(aftershockCondition);
        
        ScenarioStepChoice conditionChoice1 = new ScenarioStepChoice();
        conditionChoice1.setId("condition_adapt");
        conditionChoice1.setText("Stay low, protect head, find alternate route through debris");
        conditionChoice1.setDescription("Adapt to conditions, protect yourself, find new path");
        conditionChoice1.setCorrect(true);
        conditionChoice1.setExplanation("✓ CORRECT! Adapting to changing conditions is essential. Staying low protects from falling debris. Finding alternate routes shows good situational awareness.");
        conditionChoice1.setHealthImpact(-5);
        conditionChoice1.setNextStepId("step_consequences");
        
        ScenarioStepChoice conditionChoice2 = new ScenarioStepChoice();
        conditionChoice2.setId("condition_ignore");
        conditionChoice2.setText("Continue moving quickly, ignore debris");
        conditionChoice2.setDescription("Push through regardless of conditions");
        conditionChoice2.setCorrect(false);
        conditionChoice2.setExplanation("✗ INCORRECT! Ignoring changing conditions increases injury risk. Moving quickly through debris without protection is dangerous. Adaptability is key to survival.");
        conditionChoice2.setHealthImpact(-20);
        conditionChoice2.setNextStepId("step_consequences");
        
        conditionsStep.addChoice(conditionChoice1);
        conditionsStep.addChoice(conditionChoice2);
        
        scenario.addStep(conditionsStep);

        // Step 6: EXPERIENCE CONSEQUENCES
        ScenarioStep consequencesStep = new ScenarioStep();
        consequencesStep.setId("step_consequences");
        consequencesStep.setPhase(ScenarioPhase.CONSEQUENCES);
        consequencesStep.setTitle("Consequences");
        consequencesStep.setDescription("You have reached the designated safe zone. Emergency responders are arriving and you can see emergency vehicles approaching.\n\nYour decisions throughout the scenario have determined your physical condition and ability to evacuate successfully.\n\nThe final results will show how well you handled each critical decision point.");
        consequencesStep.setAnimationUrl("safe_zone.json");
        
        ScenarioStepChoice consequenceChoice = new ScenarioStepChoice();
        consequenceChoice.setId("consequence_view_feedback");
        consequenceChoice.setText("View my detailed performance");
        consequenceChoice.setDescription("See complete analysis and scoring");
        consequenceChoice.setCorrect(true);
        consequenceChoice.setNextStepId("step_feedback");
        
        consequencesStep.addChoice(consequenceChoice);
        
        scenario.addStep(consequencesStep);

        // Step 7: RECEIVE PREPAREDNESS FEEDBACK
        ScenarioStep feedbackStep = new ScenarioStep();
        feedbackStep.setId("step_feedback");
        feedbackStep.setPhase(ScenarioPhase.FEEDBACK);
        feedbackStep.setTitle("Preparedness Feedback");
        feedbackStep.setDescription("Your complete performance analysis will show what you did well, what could be improved, and practical tips for earthquake preparedness.");
        feedbackStep.setTerminal(true);
        
        scenario.addStep(feedbackStep);
    }

    private void createTyphoonSteps(ImmersiveScenario scenario) {
        // Step 1: DISASTER WARNING
        ScenarioStep warningStep = new ScenarioStep();
        warningStep.setId("step_typhoon_warning");
        warningStep.setPhase(ScenarioPhase.WARNING);
        warningStep.setTitle("⚠️ TYPHOON WARNING");
        warningStep.setDescription("LOCATION: You are at home in a suburban house in a coastal area.\n\nSITUATION: Official weather authorities have raised Typhoon Signal Number 3 in your area. The typhoon is expected to make landfall within 12 hours with sustained winds of 121-170 km/h and heavy rainfall.\n\nSAFETY NOTE: You have time to prepare, but conditions will deteriorate rapidly. Your decisions now will determine your safety during the storm.");
        warningStep.setAnimationUrl("typhoon_warning.json");
        warningStep.setSoundUrl("typhoon_alert.mp3");
        warningStep.setTimeLimitSeconds(10);

        ScenarioStepChoice startChoice = new ScenarioStepChoice();
        startChoice.setId("choice_start_typhoon");
        startChoice.setText("I'm ready to start");
        startChoice.setCorrect(true);
        startChoice.setNextStepId("step_typhoon_situation");
        warningStep.addChoice(startChoice);

        scenario.addStep(warningStep);
        scenario.setFirstStepId("step_typhoon_warning");

        // Step 2: EVALUATE THE SITUATION
        ScenarioStep situationStep = new ScenarioStep();
        situationStep.setId("step_typhoon_situation");
        situationStep.setPhase(ScenarioPhase.SITUATION_EVALUATION);
        situationStep.setTitle("What should you do NOW?");
        situationStep.setDescription("CURRENT CONDITIONS:\n• Wind speed: 65 km/h (growing stronger)\n• Rainfall: Moderate, expected to intensify\n• Your home: Two-story house with reinforced roof\n• Location: Low-lying coastal area, 2km from evacuation center\n• Evacuation order: NOT YET ISSUED, but being considered\n\nADDITIONAL INFO:\n• Nearby river is rising but still within banks\n• Emergency broadcast advising residents to prepare\n• Some neighbors are beginning to evacuate voluntarily\n\nTIME: You have approximately 6 hours before conditions become too dangerous to travel.\n\nQUESTION: What is your immediate action?");

        ScenarioStepChoice typhoonChoice1 = new ScenarioStepChoice();
        typhoonChoice1.setId("typhoon_prepare");
        typhoonChoice1.setText("Prepare home and gather emergency supplies");
        typhoonChoice1.setDescription("Secure windows, gather supplies, monitor official updates");
        typhoonChoice1.setCorrect(true);
        typhoonChoice1.setExplanation("✓ CORRECT! Preparation is critical before evacuation becomes mandatory. Securing your home prevents damage and gathering supplies ensures you're ready whether you stay or evacuate. Monitoring official broadcasts ensures you follow proper protocols.");
        typhoonChoice1.setHealthImpact(0);
        typhoonChoice1.setNextStepId("step_typhoon_supplies");

        ScenarioStepChoice typhoonChoice2 = new ScenarioStepChoice();
        typhoonChoice2.setId("typhoon_evacuate_now");
        typhoonChoice2.setText("Evacuate immediately to the evacuation center");
        typhoonChoice2.setDescription("Leave now before conditions worsen");
        typhoonChoice2.setCorrect(false);
        typhoonChoice2.setExplanation("✗ INCORRECT! Evacuating when no order has been issued can cause unnecessary road congestion and strain on evacuation centers. Stay at home and prepare unless an official evacuation order is issued. Only evacuate if your home is in immediate danger.");
        typhoonChoice2.setHealthImpact(-15);
        typhoonChoice2.setNextStepId("step_typhoon_supplies");

        ScenarioStepChoice typhoonChoice3 = new ScenarioStepChoice();
        typhoonChoice3.setId("typhoon_wait");
        typhoonChoice3.setText("Wait and see if the situation worsens");
        typhoonChoice3.setDescription("Monitor the situation before taking action");
        typhoonChoice3.setCorrect(false);
        typhoonChoice3.setExplanation("✗ INCORRECT! Waiting without preparation is dangerous. Typhoon conditions can deteriorate rapidly, leaving you unprepared. Always prepare early when warnings are issued, even if evacuation isn't ordered yet.");
        typhoonChoice3.setHealthImpact(-25);
        typhoonChoice3.setNextStepId("step_typhoon_supplies");

        situationStep.addChoice(typhoonChoice1);
        situationStep.addChoice(typhoonChoice2);
        situationStep.addChoice(typhoonChoice3);

        scenario.addStep(situationStep);

        // Step 3: SELECT EMERGENCY SUPPLIES
        ScenarioStep suppliesStep = new ScenarioStep();
        suppliesStep.setId("step_typhoon_supplies");
        suppliesStep.setPhase(ScenarioPhase.SUPPLIES_SELECTION);
        suppliesStep.setTitle("Select Emergency Supplies");
        suppliesStep.setDescription("The typhoon is approaching. You need to gather your emergency supplies before conditions worsen.\n\nINSTRUCTIONS: Select up to 10 items from the available supplies. Consider weight, importance, and whether they will help you survive in your home or during evacuation.\n\nHINT: Essential items include communication, lighting, medical supplies, food, water, and documents. Avoid heavy non-essential items that will slow you down if evacuation becomes necessary.");
        suppliesStep.setRequiresSupplies(true);
        suppliesStep.setMaxSuppliesAllowed(10);
        suppliesStep.setTimeLimitSeconds(45);
        suppliesStep.setTerminal(false);

        scenario.addStep(suppliesStep);

        // Step 4: CHOOSE PREPAREDNESS OR EVACUATION ACTION
        ScenarioStep evacuationStep = new ScenarioStep();
        evacuationStep.setId("step_typhoon_evacuation");
        evacuationStep.setPhase(ScenarioPhase.EVACUATION_ACTIONS);
        evacuationStep.setTitle("Evacuation Decision");
        evacuationStep.setDescription("CONDITION UPDATE: 4 hours later.\n\nNEW SITUATION:\n• Wind speed: 110 km/h (dangerous conditions approaching)\n• Rainfall: Heavy, street flooding beginning\n• Official broadcast: Evacuation order NOT YET issued for your zone\n• Nearby river: Rising quickly, approaching warning level\n• Emergency alert: Residents in low-lying areas advised to consider voluntary evacuation\n\nYOUR HOME STATUS:\n• Windows and doors secured\n• Emergency supplies gathered\n• Some roof tiles loose but structure appears sound\n\nQUESTION: What is your decision now?");

        ScenarioStepChoice evacChoice1 = new ScenarioStepChoice();
        evacChoice1.setId("typhoon_stay_secure");
        evacChoice1.setText("Stay in secured home, continue monitoring");
        evacChoice1.setDescription("Remain in prepared home, monitor official updates");
        evacChoice1.setCorrect(true);
        evacChoice1.setExplanation("✓ CORRECT! Your home is secured and you have supplies. Since no evacuation order has been issued, staying put with continued monitoring is appropriate. Your home provides better shelter than travel in dangerous conditions. Be ready to evacuate if conditions worsen or an order is issued.");
        evacChoice1.setHealthImpact(0);
        evacChoice1.setNextStepId("step_typhoon_conditions");

        ScenarioStepChoice evacChoice2 = new ScenarioStepChoice();
        evacChoice2.setId("typhoon_evacuate_now");
        evacChoice2.setText("Evacuate now to the evacuation center");
        evacChoice2.setDescription("Leave immediately to reach safety");
        evacChoice2.setCorrect(false);
        evacChoice2.setExplanation("✗ INCORRECT! Traveling in 110 km/h winds is extremely dangerous. Flying debris, fallen trees, and flooded roads pose severe risks. The evacuation center may be full. Stay in your secured home unless an official evacuation order is issued or your home becomes unsafe.");
        evacChoice2.setHealthImpact(-40);
        evacChoice2.setNextStepId("step_typhoon_conditions");

        ScenarioStepChoice evacChoice3 = new ScenarioStepChoice();
        evacChoice3.setId("typhoon_ignore_warnings");
        evacChoice3.setText("Continue normal activities, ignore warnings");
        evacChoice3.setDescription("Go about your day as usual");
        evacChoice3.setCorrect(false);
        evacChoice3.setExplanation("✗ INCORRECT! Ignoring typhoon warnings is life-threatening. Conditions will rapidly become too dangerous for normal activities. You must take shelter in a secure interior room away from windows. Disregarding warnings puts you at high risk of injury from wind and debris.");
        evacChoice3.setHealthImpact(-50);
        evacChoice3.setNextStepId("step_typhoon_conditions");

        evacuationStep.addChoice(evacChoice1);
        evacuationStep.addChoice(evacChoice2);
        evacuationStep.addChoice(evacChoice3);

        scenario.addStep(evacuationStep);

        // Step 5: FACE CHANGING CONDITIONS
        ScenarioStep conditionsStep = new ScenarioStep();
        conditionsStep.setId("step_typhoon_conditions");
        conditionsStep.setPhase(ScenarioPhase.CHANGING_CONDITIONS);
        conditionsStep.setTitle("⚠️ CONDITION UPDATE!");
        conditionsStep.setDescription("CONDITION UPDATE: 2 hours later - typhoon conditions have intensified.\n\nNEW HAZARDS:\n• Wind speed: 150 km/h (extremely dangerous)\n• Official evacuation order NOW ISSUED for your zone\n• Nearby river: Flooding streets near your home\n• Roof damage: Several tiles blown off, water entering attic\n• Power outage: No electricity\n• Communication: Phone lines intermittent\n\nCRITICAL DECISION: You must decide whether to evacuate now or shelter in place.");
        conditionsStep.setAnimationUrl("typhoon_conditions.json");
        conditionsStep.setSoundUrl("typhoon_conditions_sound.mp3");

        DisasterCondition floodCondition = new DisasterCondition();
        floodCondition.setId("street_flooding");
        floodCondition.setDescription("Street flooding blocking evacuation routes");
        floodCondition.setSeverity("HIGH");
        floodCondition.setTimeToImpact(0);
        floodCondition.setEffectOnPlayer("Evacuation routes partially blocked, travel extremely dangerous");
        floodCondition.setRecommendedAction("If evacuation necessary, use highest ground route, avoid flooded areas");
        floodCondition.setLifeThreatening(true);
        conditionsStep.addCondition(floodCondition);

        ScenarioStepChoice conditionChoice1 = new ScenarioStepChoice();
        conditionChoice1.setId("typhoon_evacuate_final");
        conditionChoice1.setText("Evacuate immediately using safest route");
        conditionChoice1.setDescription("Leave now despite conditions, avoid flooded areas");
        conditionChoice1.setCorrect(true);
        conditionChoice1.setExplanation("✓ CORRECT! With an official evacuation order and roof damage, evacuation is now necessary despite conditions. Use the highest ground route, avoid flooded streets, move quickly but carefully. Your preparations give you the best chance of safe evacuation.");
        conditionChoice1.setHealthImpact(-10);
        conditionChoice1.setNextStepId("step_typhoon_consequences");

        ScenarioStepChoice conditionChoice2 = new ScenarioStepChoice();
        conditionChoice2.setId("typhoon_shelter_in_place");
        conditionChoice2.setText("Shelter in place, move to interior room");
        conditionChoice2.setDescription("Stay in home, move to safest interior location");
        conditionChoice2.setCorrect(false);
        conditionChoice2.setExplanation("✗ INCORRECT! With official evacuation order and roof damage (water entering), sheltering in place is too dangerous. The roof may fail completely, and rising floodwaters could trap you. When an evacuation order is issued during roof damage, you must evacuate while routes are still passable.");
        conditionChoice2.setHealthImpact(-35);
        conditionChoice2.setNextStepId("step_typhoon_consequences");

        conditionsStep.addChoice(conditionChoice1);
        conditionsStep.addChoice(conditionChoice2);

        scenario.addStep(conditionsStep);

        // Step 6: EXPERIENCE CONSEQUENCES
        ScenarioStep consequencesStep = new ScenarioStep();
        consequencesStep.setId("step_typhoon_consequences");
        consequencesStep.setPhase(ScenarioPhase.CONSEQUENCES);
        consequencesStep.setTitle("Consequences");
        consequencesStep.setDescription("You have reached the evacuation center (or sheltered successfully). Emergency responders are present and conditions are being monitored.\n\nYour decisions throughout the scenario have determined your safety and preparedness level.\n\nThe final results will show how well you handled each critical decision point during the typhoon.");
        consequencesStep.setAnimationUrl("shelter_safe.json");

        ScenarioStepChoice consequenceChoice = new ScenarioStepChoice();
        consequenceChoice.setId("typhoon_consequence_view_feedback");
        consequenceChoice.setText("View my detailed performance");
        consequenceChoice.setDescription("See complete analysis and scoring");
        consequenceChoice.setCorrect(true);
        consequenceChoice.setNextStepId("step_typhoon_feedback");

        consequencesStep.addChoice(consequenceChoice);

        scenario.addStep(consequencesStep);

        // Step 7: RECEIVE PREPAREDNESS FEEDBACK
        ScenarioStep feedbackStep = new ScenarioStep();
        feedbackStep.setId("step_typhoon_feedback");
        feedbackStep.setPhase(ScenarioPhase.FEEDBACK);
        feedbackStep.setTitle("Typhoon Preparedness Feedback");
        feedbackStep.setDescription("Your complete performance analysis will show what you did well, what could be improved, and practical tips for typhoon preparedness.");
        feedbackStep.setTerminal(true);

        scenario.addStep(feedbackStep);
    }

    private void createFloodSteps(ImmersiveScenario scenario) {
        // Step 1: DISASTER WARNING
        ScenarioStep warningStep = new ScenarioStep();
        warningStep.setId("step_flood_warning");
        warningStep.setPhase(ScenarioPhase.WARNING);
        warningStep.setTitle("⚠️ FLASH FLOOD WARNING");
        warningStep.setDescription("LOCATION: You are at home in a one-story house near a small river.\n\nSITUATION: Heavy rainfall has been falling for 6 hours. Local authorities have issued a flash flood warning for your area. Water levels are rising rapidly and conditions are expected to worsen quickly.\n\nSAFETY NOTE: Flash floods can happen with little warning. Water levels can rise by several feet in minutes. Your immediate decisions are critical for survival.");
        warningStep.setAnimationUrl("flood_warning.json");
        warningStep.setSoundUrl("flood_alert.mp3");
        warningStep.setTimeLimitSeconds(10);

        ScenarioStepChoice startChoice = new ScenarioStepChoice();
        startChoice.setId("choice_start_flood");
        startChoice.setText("I'm ready to start");
        startChoice.setCorrect(true);
        startChoice.setNextStepId("step_flood_situation");
        warningStep.addChoice(startChoice);

        scenario.addStep(warningStep);
        scenario.setFirstStepId("step_flood_warning");

        // Step 2: EVALUATE THE SURROUNDINGS
        ScenarioStep situationStep = new ScenarioStep();
        situationStep.setId("step_flood_situation");
        situationStep.setPhase(ScenarioPhase.SITUATION_EVALUATION);
        situationStep.setTitle("What should you do NOW?");
        situationStep.setDescription("CURRENT CONDITIONS:\n• Rainfall: Extremely heavy, no sign of stopping\n• River level: Rising rapidly, approaching warning level\n• Your home: One-story house, 50 meters from river\n• Evacuation route: Main road to high ground (2km away)\n• Ground floor: Currently dry but water visible in yard\n\nADDITIONAL INFO:\n• Emergency broadcast advising immediate evacuation\n• Some neighbors have already left\n• Water beginning to cover your driveway\n\nTIME: You have approximately 15 minutes before your home becomes unsafe.\n\nQUESTION: What is your immediate action?");

        ScenarioStepChoice floodChoice1 = new ScenarioStepChoice();
        floodChoice1.setId("flood_evacuate_immediately");
        floodChoice1.setText("Evacuate immediately to higher ground");
        floodChoice1.setDescription("Leave now via main road to high ground");
        floodChoice1.setCorrect(true);
        floodChoice1.setExplanation("✓ CORRECT! Immediate evacuation during a flash flood warning is critical. Moving to higher ground before roads become flooded is the safest action. Taking essential supplies and following the evacuation route gives you the best chance of safety.");
        floodChoice1.setHealthImpact(0);
        floodChoice1.setNextStepId("step_flood_supplies");

        ScenarioStepChoice floodChoice2 = new ScenarioStepChoice();
        floodChoice2.setId("flood_gather_supplies");
        floodChoice2.setText("Gather supplies before evacuating");
        floodChoice2.setDescription("Collect items first, then leave");
        floodChoice2.setCorrect(false);
        floodChoice2.setExplanation("✗ INCORRECT! During a flash flood, water can rise extremely fast. Taking time to gather supplies instead of evacuating immediately is dangerous. You should have a grab-and-go emergency kit ready. Prioritize getting to safety over collecting items.");
        floodChoice2.setHealthImpact(-20);
        floodChoice2.setNextStepId("step_flood_supplies");

        ScenarioStepChoice floodChoice3 = new ScenarioStepChoice();
        floodChoice3.setId("flood_wait_see");
        floodChoice3.setText("Wait and see if water gets worse");
        floodChoice3.setDescription("Monitor the situation before acting");
        floodChoice3.setCorrect(false);
        floodChoice3.setExplanation("✗ INCORRECT! Waiting during a flash flood is life-threatening. Water levels can rise by several feet in minutes, trapping you. When a flash flood warning is issued, you must move to higher ground immediately. Do not wait to see if conditions worsen.");
        floodChoice3.setHealthImpact(-35);
        floodChoice3.setNextStepId("step_flood_supplies");

        situationStep.addChoice(floodChoice1);
        situationStep.addChoice(floodChoice2);
        situationStep.addChoice(floodChoice3);

        scenario.addStep(situationStep);

        // Step 3: SELECT EMERGENCY SUPPLIES
        ScenarioStep suppliesStep = new ScenarioStep();
        suppliesStep.setId("step_flood_supplies");
        suppliesStep.setPhase(ScenarioPhase.SUPPLIES_SELECTION);
        suppliesStep.setTitle("Select Emergency Supplies");
        suppliesStep.setDescription("You need to grab essential supplies quickly before evacuating. Every second counts as water is rising.\n\nINSTRUCTIONS: Select up to 8 items from the available supplies. Focus on lightweight, essential items that will help you survive and signal for help.\n\nHINT: Essential items include lighting, medical supplies, water, signaling devices, and important documents. Avoid heavy non-essential items that will slow you down in rising water.");
        suppliesStep.setRequiresSupplies(true);
        suppliesStep.setMaxSuppliesAllowed(8);
        suppliesStep.setTimeLimitSeconds(45);
        suppliesStep.setTerminal(false);

        scenario.addStep(suppliesStep);

        // Step 4: CHOOSE EVACUATION ACTIONS
        ScenarioStep evacuationStep = new ScenarioStep();
        evacuationStep.setId("step_flood_evacuation");
        evacuationStep.setPhase(ScenarioPhase.EVACUATION_ACTIONS);
        evacuationStep.setTitle("Evacuation Decision");
        evacuationStep.setDescription("CONDITION UPDATE: 10 minutes later.\n\nNEW SITUATION:\n• Water level: Flooded your yard, approaching front door\n• Main road: Partially flooded but still passable\n• Alternative route: Through wooded area to high ground (longer)\n• Emergency broadcast: Evacuation route still open, use caution\n• Visible hazards: Downed power lines in distance, swift water on road\n\nYOUR SUPPLIES: You have your selected items ready.\n\nQUESTION: Which evacuation route do you take?");

        ScenarioStepChoice evacChoice1 = new ScenarioStepChoice();
        evacChoice1.setId("flood_main_road");
        evacChoice1.setText("Take main road cautiously to high ground");
        evacChoice1.setDescription("Use main evacuation route, avoid deep water");
        evacChoice1.setCorrect(true);
        evacChoice1.setExplanation("✓ CORRECT! The main road is the designated evacuation route and is still passable. Move cautiously, avoid the deepest water, and stay away from downed power lines. This is the fastest and safest route to high ground when properly executed.");
        evacChoice1.setHealthImpact(0);
        evacChoice1.setNextStepId("step_flood_conditions");

        ScenarioStepChoice evacChoice2 = new ScenarioStepChoice();
        evacChoice2.setId("flood_wooded_route");
        evacChoice2.setText("Take wooded alternative route");
        evacChoice2.setDescription("Use longer route through woods to avoid water");
        evacChoice2.setCorrect(false);
        evacChoice2.setExplanation("✗ INCORRECT! The wooded route is longer and may have hidden hazards like fallen trees, mud, or uneven ground. During a flash flood, speed to high ground is critical. Take the designated evacuation route while it's still passable.");
        evacChoice2.setHealthImpact(-15);
        evacChoice2.setNextStepId("step_flood_conditions");

        ScenarioStepChoice evacChoice3 = new ScenarioStepChoice();
        evacChoice3.setId("flood_shelter_home");
        evacChoice3.setText("Shelter in the attic instead of evacuating");
        evacChoice3.setDescription("Go upstairs to attic for safety");
        evacChoice3.setCorrect(false);
        evacChoice3.setExplanation("✗ INCORRECT! Sheltering in an attic during a flood is extremely dangerous. If water continues to rise, you can become trapped with no escape route. Also, attics can be difficult for rescuers to reach. Evacuate to high ground while you still can.");
        evacChoice3.setHealthImpact(-40);
        evacChoice3.setNextStepId("step_flood_conditions");

        evacuationStep.addChoice(evacChoice1);
        evacuationStep.addChoice(evacChoice2);
        evacuationStep.addChoice(evacChoice3);

        scenario.addStep(evacuationStep);

        // Step 5: FLOOD CONDITIONS CHANGE
        ScenarioStep conditionsStep = new ScenarioStep();
        conditionsStep.setId("step_flood_conditions");
        conditionsStep.setPhase(ScenarioPhase.CHANGING_CONDITIONS);
        conditionsStep.setTitle("⚠️ HAZARD UPDATE!");
        conditionsStep.setDescription("CONDITION UPDATE: 5 minutes into evacuation.\n\nNEW HAZARDS:\n• Water level: Main road now has deeper sections, some vehicles stuck\n• Electrical hazard: Downed power line across your path\n• Swift water: Water moving faster, dangerous if swept away\n• Visibility: Heavy rain reducing visibility\n• Escape options: The main road ahead is now blocked by a downed power line\n\nCRITICAL DECISION: You must choose how to proceed safely without touching floodwater or electrical hazards.");
        conditionsStep.setAnimationUrl("flood_conditions.json");
        conditionsStep.setSoundUrl("flood_conditions_sound.mp3");

        DisasterCondition electricalCondition = new DisasterCondition();
        electricalCondition.setId("downed_power_line");
        electricalCondition.setDescription("Downed power line blocking evacuation route");
        electricalCondition.setSeverity("CRITICAL");
        electricalCondition.setTimeToImpact(0);
        electricalCondition.setEffectOnPlayer("Cannot use main road, risk of electrocution");
        electricalCondition.setRecommendedAction("Find alternate route to high ground, stay at least 10 meters from power line");
        electricalCondition.setLifeThreatening(true);
        conditionsStep.addCondition(electricalCondition);

        ScenarioStepChoice conditionChoice1 = new ScenarioStepChoice();
        conditionChoice1.setId("flood_alternate_route");
        conditionChoice1.setText("Take alternate route around power line");
        conditionChoice1.setDescription("Find safe path to avoid electrical hazard");
        conditionChoice1.setCorrect(true);
        conditionChoice1.setExplanation("✓ CORRECT! The downed power line is a critical electrical hazard. Finding an alternate route to avoid it is essential. Never attempt to cross or go near downed power lines. Stay at least 10 meters away and find a safe path to high ground.");
        conditionChoice1.setHealthImpact(-5);
        conditionChoice1.setNextStepId("step_flood_consequences");

        ScenarioStepChoice conditionChoice2 = new ScenarioStepChoice();
        conditionChoice2.setId("flood_go_around_water");
        conditionChoice2.setText("Go around through shallow water");
        conditionChoice2.setDescription("Cross water to bypass the power line");
        conditionChoice2.setCorrect(false);
        conditionChoice2.setExplanation("✗ INCORRECT! Entering floodwater is extremely dangerous. Water can be deeper or faster than it appears, and may contain hidden hazards like debris, holes, or electrical currents. Never walk or drive through floodwater, even if it looks shallow.");
        conditionChoice2.setHealthImpact(-35);
        conditionChoice2.setNextStepId("step_flood_consequences");

        conditionsStep.addChoice(conditionChoice1);
        conditionsStep.addChoice(conditionChoice2);

        scenario.addStep(conditionsStep);

        // Step 6: EXPERIENCE CONSEQUENCES
        ScenarioStep consequencesStep = new ScenarioStep();
        consequencesStep.setId("step_flood_consequences");
        consequencesStep.setPhase(ScenarioPhase.CONSEQUENCES);
        consequencesStep.setTitle("Consequences");
        consequencesStep.setDescription("You have reached high ground at the designated safe area. Emergency responders are present and are assisting evacuees.\n\nYour decisions throughout the scenario have determined your safety and ability to reach higher ground successfully.\n\nThe final results will show how well you handled each critical decision point during the flood.");
        consequencesStep.setAnimationUrl("high_ground_safe.json");

        ScenarioStepChoice consequenceChoice = new ScenarioStepChoice();
        consequenceChoice.setId("flood_consequence_view_feedback");
        consequenceChoice.setText("View my detailed performance");
        consequenceChoice.setDescription("See complete analysis and scoring");
        consequenceChoice.setCorrect(true);
        consequenceChoice.setNextStepId("step_flood_feedback");

        consequencesStep.addChoice(consequenceChoice);

        scenario.addStep(consequencesStep);

        // Step 7: RECEIVE PREPAREDNESS FEEDBACK
        ScenarioStep feedbackStep = new ScenarioStep();
        feedbackStep.setId("step_flood_feedback");
        feedbackStep.setPhase(ScenarioPhase.FEEDBACK);
        feedbackStep.setTitle("Flood Preparedness Feedback");
        feedbackStep.setDescription("Your complete performance analysis will show what you did well, what could be improved, and practical tips for flood preparedness.");
        feedbackStep.setTerminal(true);

        scenario.addStep(feedbackStep);
    }

    private void createFireSteps(ImmersiveScenario scenario) {
        // Step 1: FIRE WARNING
        ScenarioStep warningStep = new ScenarioStep();
        warningStep.setId("step_fire_warning");
        warningStep.setPhase(ScenarioPhase.WARNING);
        warningStep.setTitle("⚠️ FIRE ALARM");
        warningStep.setDescription("LOCATION: You are on the 3rd floor of a 5-story office building.\n\nSITUATION: The fire alarm has activated. You can smell smoke and see it rising from the vents. An announcement urges everyone to evacuate immediately using the stairs.\n\nSAFETY NOTE: Every second counts in a fire. Smoke rises faster than fire and can fill a room in minutes. Your immediate decisions are critical for survival.");
        warningStep.setAnimationUrl("fire_warning.json");
        warningStep.setSoundUrl("fire_alert.mp3");
        warningStep.setTimeLimitSeconds(8);

        ScenarioStepChoice startChoice = new ScenarioStepChoice();
        startChoice.setId("choice_start_fire");
        startChoice.setText("I'm ready to start");
        startChoice.setCorrect(true);
        startChoice.setNextStepId("step_fire_situation");
        warningStep.addChoice(startChoice);

        scenario.addStep(warningStep);
        scenario.setFirstStepId("step_fire_warning");

        // Step 2: EVALUATE THE ENVIRONMENT
        ScenarioStep situationStep = new ScenarioStep();
        situationStep.setId("step_fire_situation");
        situationStep.setPhase(ScenarioPhase.SITUATION_EVALUATION);
        situationStep.setTitle("What should you do NOW?");
        situationStep.setDescription("CURRENT CONDITIONS:\n• Smoke: Visible and rising from vents, light haze in hallway\n• Fire location: Unknown, but somewhere on lower floors\n• Your location: 3rd floor office\n• Exits: Stairwell to your left, elevator to your right\n• Visibility: Still clear but deteriorating\n\nADDITIONAL INFO:\n• Emergency announcement: Use stairs only, do not use elevators\n• Coworkers: Some are evacuating, others are gathering belongings\n• Time: You have approximately 2 minutes before smoke becomes heavy\n\nQUESTION: What is your immediate action?");

        ScenarioStepChoice fireChoice1 = new ScenarioStepChoice();
        fireChoice1.setId("fire_evacuate_stairs");
        fireChoice1.setText("Evacuate immediately using stairs");
        fireChoice1.setDescription("Leave now via stairwell, don't delay");
        fireChoice1.setCorrect(true);
        fireChoice1.setExplanation("✓ CORRECT! Immediate evacuation using stairs is the correct action. Elevators can fail during fires and become death traps. Smoke rises, so moving down quickly is essential. Every second of delay increases danger from smoke inhalation.");
        fireChoice1.setHealthImpact(0);
        fireChoice1.setNextStepId("step_fire_supplies");

        ScenarioStepChoice fireChoice2 = new ScenarioStepChoice();
        fireChoice2.setId("fire_use_elevator");
        fireChoice2.setText("Use elevator to exit quickly");
        fireChoice2.setDescription("Take elevator for faster evacuation");
        fireChoice2.setCorrect(false);
        fireChoice2.setExplanation("✗ INCORRECT! Never use elevators during a fire. Elevators can stop working due to power failure, become smoke-filled chambers, or open onto burning floors. They are death traps in fires. Always use stairs for evacuation.");
        fireChoice2.setHealthImpact(-50);
        fireChoice2.setNextStepId("step_fire_supplies");

        ScenarioStepChoice fireChoice3 = new ScenarioStepChoice();
        fireChoice3.setId("fire_gather_items");
        fireChoice3.setText("Gather belongings before evacuating");
        fireChoice3.setDescription("Collect laptop, documents, then leave");
        fireChoice3.setCorrect(false);
        fireChoice3.setExplanation("✗ INCORRECT! Gathering belongings during a fire is life-threatening. Smoke can fill a room in minutes, and every second of delay increases risk. Your life is more valuable than any possession. Evacuate immediately.");
        fireChoice3.setHealthImpact(-25);
        fireChoice3.setNextStepId("step_fire_supplies");

        situationStep.addChoice(fireChoice1);
        situationStep.addChoice(fireChoice2);
        situationStep.addChoice(fireChoice3);

        scenario.addStep(situationStep);

        // Step 3: SELECT EMERGENCY SUPPLIES
        ScenarioStep suppliesStep = new ScenarioStep();
        suppliesStep.setId("step_fire_supplies");
        suppliesStep.setPhase(ScenarioPhase.SUPPLIES_SELECTION);
        suppliesStep.setTitle("Select Emergency Supplies");
        suppliesStep.setDescription("You reach the stairwell but notice a small shelf with emergency items nearby. You only have seconds before smoke becomes heavy.\n\nINSTRUCTIONS: Select up to 6 items from the available supplies. Only grab items that are immediately accessible and will help you survive or signal for help.\n\nHINT: Essential items include protection from smoke, lighting, communication, and first aid. Avoid heavy items or non-essentials that will slow you down.");
        suppliesStep.setRequiresSupplies(true);
        suppliesStep.setMaxSuppliesAllowed(6);
        suppliesStep.setTimeLimitSeconds(30);
        suppliesStep.setTerminal(false);

        scenario.addStep(suppliesStep);

        // Step 4: CHOOSE EVACUATION ACTION
        ScenarioStep evacuationStep = new ScenarioStep();
        evacuationStep.setId("step_fire_evacuation");
        evacuationStep.setPhase(ScenarioPhase.EVACUATION_ACTIONS);
        evacuationStep.setTitle("Evacuation Decision");
        evacuationStep.setDescription("CONDITION UPDATE: You are in the stairwell, descending from 3rd floor.\n\nNEW SITUATION:\n• Smoke: Visible in stairwell, light but getting heavier\n• Fire location: Sounds of fire from 2nd floor\n• Routes: Continue down stairs, or go up to roof\n• Roof access: Possible through roof hatch on 5th floor\n• Door to 2nd floor: Smoke billowing from underneath\n\nADDITIONAL INFO:\n• Emergency broadcast: Fire on 2nd floor, continue descending\n• Some people above you are going to roof\n• Stairwell is getting smoky but still passable\n\nQUESTION: Which evacuation route do you take?");

        ScenarioStepChoice evacChoice1 = new ScenarioStepChoice();
        evacChoice1.setId("fire_continue_down");
        evacChoice1.setText("Continue down stairs to exit");
        evacChoice1.setDescription("Keep descending through smoke to ground floor");
        evacChoice1.setCorrect(true);
        evacChoice1.setExplanation("✓ CORRECT! Continuing down to the ground floor is the safest route. Despite the smoke, the stairwell is still passable and leads directly outside. Going to the roof can be dangerous if fire spreads upward and roof access may be blocked.");
        evacChoice1.setHealthImpact(-5);
        evacChoice1.setNextStepId("step_fire_conditions");

        ScenarioStepChoice evacChoice2 = new ScenarioStepChoice();
        evacChoice2.setId("fire_go_to_roof");
        evacChoice2.setText("Go up to roof for rescue");
        evacChoice2.setDescription("Ascend to roof for helicopter rescue");
        evacChoice2.setCorrect(false);
        evacChoice2.setExplanation("✗ INCORRECT! Going to the roof during a fire is extremely dangerous. Fire spreads upward, so you may be moving toward the fire. Roof access may be blocked or locked. Helicopter rescue is not guaranteed. Continue descending to the ground floor exit.");
        evacChoice2.setHealthImpact(-30);
        evacChoice2.setNextStepId("step_fire_conditions");

        ScenarioStepChoice evacChoice3 = new ScenarioStepChoice();
        evacChoice3.setId("fire_wait_clear");
        evacChoice3.setText("Wait for smoke to clear before moving");
        evacChoice3.setDescription("Stop in stairwell until conditions improve");
        evacChoice3.setCorrect(false);
        evacChoice3.setExplanation("✗ INCORRECT! Waiting for smoke to clear is dangerous. Smoke will only get heavier, not clearer. Fire spreads quickly, and you may become trapped. Keep moving down the stairs while you still can. Every second of waiting increases risk.");
        evacChoice3.setHealthImpact(-35);
        evacChoice3.setNextStepId("step_fire_conditions");

        evacuationStep.addChoice(evacChoice1);
        evacuationStep.addChoice(evacChoice2);
        evacuationStep.addChoice(evacChoice3);

        scenario.addStep(evacuationStep);

        // Step 5: CONDITIONS CHANGE
        ScenarioStep conditionsStep = new ScenarioStep();
        conditionsStep.setId("step_fire_conditions");
        conditionsStep.setPhase(ScenarioPhase.CHANGING_CONDITIONS);
        conditionsStep.setTitle("⚠️ HAZARD UPDATE!");
        conditionsStep.setDescription("CONDITION UPDATE: You reach the 2nd floor landing.\n\nNEW HAZARDS:\n• Fire: Visible flames and heavy smoke from 2nd floor corridor\n• Heat: Intense heat radiating from corridor\n• Smoke: Very heavy, visibility severely reduced\n• Route blocked: Fire blocking your path down the stairs\n• Alternate options: Exit through 2nd floor window or go back up\n\nCRITICAL DECISION: The stairwell is blocked by fire. You must choose a safe alternate route to escape.");
        conditionsStep.setAnimationUrl("fire_conditions.json");
        conditionsStep.setSoundUrl("fire_conditions_sound.mp3");

        DisasterCondition fireCondition = new DisasterCondition();
        fireCondition.setId("stairwell_blocked");
        fireCondition.setDescription("Fire blocking stairwell descent route");
        fireCondition.setSeverity("CRITICAL");
        fireCondition.setTimeToImpact(0);
        fireCondition.setEffectOnPlayer("Cannot continue down stairs, must find alternate exit");
        fireCondition.setRecommendedAction("Use window escape or find alternate stairwell if available");
        fireCondition.setLifeThreatening(true);
        conditionsStep.addCondition(fireCondition);

        ScenarioStepChoice conditionChoice1 = new ScenarioStepChoice();
        conditionChoice1.setId("fire_window_escape");
        conditionChoice1.setText("Escape through nearby window");
        conditionChoice1.setDescription("Use window to exit to safety");
        conditionChoice1.setCorrect(true);
        conditionChoice1.setExplanation("✓ CORRECT! When the stairwell is blocked by fire, using a window escape is the appropriate action. Check if you can safely reach the ground or an adjacent balcony. If you must jump, try to minimize height. This is safer than going back up toward the fire.");
        conditionChoice1.setHealthImpact(-10);
        conditionChoice1.setNextStepId("step_fire_consequences");

        ScenarioStepChoice conditionChoice2 = new ScenarioStepChoice();
        conditionChoice2.setId("fire_go_back_up");
        conditionChoice2.setText("Go back up to find another route");
        conditionChoice2.setDescription("Return upward to find alternate exit");
        conditionChoice2.setCorrect(false);
        conditionChoice2.setExplanation("✗ INCORRECT! Going back up moves you toward the fire and the smoke source. Fire spreads upward, so upper floors are more dangerous. This also wastes precious time. Find a way out on your current floor or use the window escape option.");
        conditionChoice2.setHealthImpact(-40);
        conditionChoice2.setNextStepId("step_fire_consequences");

        conditionsStep.addChoice(conditionChoice1);
        conditionsStep.addChoice(conditionChoice2);

        scenario.addStep(conditionsStep);

        // Step 6: EXPERIENCE CONSEQUENCES
        ScenarioStep consequencesStep = new ScenarioStep();
        consequencesStep.setId("step_fire_consequences");
        consequencesStep.setPhase(ScenarioPhase.CONSEQUENCES);
        consequencesStep.setTitle("Consequences");
        consequencesStep.setDescription("You have successfully exited the building and reached the designated assembly area. Emergency responders are present and are managing the fire.\n\nYour decisions throughout the scenario have determined your safety and ability to escape successfully.\n\nThe final results will show how well you handled each critical decision point during the fire.");
        consequencesStep.setAnimationUrl("outside_safe.json");

        ScenarioStepChoice consequenceChoice = new ScenarioStepChoice();
        consequenceChoice.setId("fire_consequence_view_feedback");
        consequenceChoice.setText("View my detailed performance");
        consequenceChoice.setDescription("See complete analysis and scoring");
        consequenceChoice.setCorrect(true);
        consequenceChoice.setNextStepId("step_fire_feedback");

        consequencesStep.addChoice(consequenceChoice);

        scenario.addStep(consequencesStep);

        // Step 7: RECEIVE PREPAREDNESS FEEDBACK
        ScenarioStep feedbackStep = new ScenarioStep();
        feedbackStep.setId("step_fire_feedback");
        feedbackStep.setPhase(ScenarioPhase.FEEDBACK);
        feedbackStep.setTitle("Fire Preparedness Feedback");
        feedbackStep.setDescription("Your complete performance analysis will show what you did well, what could be improved, and practical tips for fire preparedness.");
        feedbackStep.setTerminal(true);

        scenario.addStep(feedbackStep);
    }

    // Basic scenarios for other disaster types (can be expanded in future phases)
    private ImmersiveScenario createTyphoonScenario() {
        ImmersiveScenario scenario = new ImmersiveScenario();
        scenario.setId("typhoon_safe_choice");
        scenario.setType(DisasterSimulationType.TYPHOON);
        scenario.setTitle("TYPHOON: THE SAFE CHOICE");
        scenario.setDescription("Receive an official typhoon warning while at home. Assess your location, prepare supplies, secure your home, and decide whether to evacuate based on official instructions and local hazards.");
        scenario.setWarningMessage("⚠️ TYPHOON WARNING: Signal Number 3 raised in your area. Strong winds and heavy rainfall expected within 12 hours. Prepare immediately and monitor official advisories.");
        scenario.setWarningAnimationUrl("typhoon_warning.json");
        scenario.setWarningSoundUrl("typhoon_alert.mp3");
        scenario.setImageUrl("https://example.com/typhoon_scene.jpg");
        scenario.setMaxSuppliesAllowed(10);
        scenario.setTotalTimeLimitSeconds(300);
        scenario.setXpReward(120);
        scenario.setCoinReward(60);
        scenario.setDifficulty(2);
        scenario.setUnlocked(true);

        List<EmergencySupply> supplies = createTyphoonSupplies();
        scenario.setAvailableSupplies(supplies);

        createTyphoonSteps(scenario);

        return scenario;
    }

    private ImmersiveScenario createFloodScenario() {
        ImmersiveScenario scenario = new ImmersiveScenario();
        scenario.setId("flood_rising_decisions");
        scenario.setType(DisasterSimulationType.FLOOD);
        scenario.setTitle("FLOOD: RISING DECISIONS");
        scenario.setDescription("Receive a flood warning during heavy rainfall. Assess your surroundings, prepare essential supplies if safe, and choose appropriate evacuation or sheltering actions based on the situation.");
        scenario.setWarningMessage("⚠️ FLASH FLOOD WARNING: Heavy rainfall has caused rapid water level rise in your area. Move to higher ground immediately and avoid all floodwaters.");
        scenario.setWarningAnimationUrl("flood_warning.json");
        scenario.setWarningSoundUrl("flood_alert.mp3");
        scenario.setImageUrl("https://example.com/flood_scene.jpg");
        scenario.setMaxSuppliesAllowed(8);
        scenario.setTotalTimeLimitSeconds(300);
        scenario.setXpReward(110);
        scenario.setCoinReward(55);
        scenario.setDifficulty(2);
        scenario.setUnlocked(true);

        List<EmergencySupply> supplies = createFloodSupplies();
        scenario.setAvailableSupplies(supplies);

        createFloodSteps(scenario);

        return scenario;
    }

    private ImmersiveScenario createFireScenario() {
        ImmersiveScenario scenario = new ImmersiveScenario();
        scenario.setId("fire_safe_way");
        scenario.setType(DisasterSimulationType.FIRE);
        scenario.setTitle("FIRE: FIND THE SAFE WAY");
        scenario.setDescription("A fire alarm activates inside a building. Assess your location, avoid smoke, choose an appropriate escape route, and respond when one route becomes blocked.");
        scenario.setWarningMessage("⚠️ FIRE ALARM: Emergency alarm activated. Smoke detected in the building. Evacuate immediately using stairs. Do not use elevators.");
        scenario.setWarningAnimationUrl("fire_warning.json");
        scenario.setWarningSoundUrl("fire_alert.mp3");
        scenario.setImageUrl("https://example.com/fire_scene.jpg");
        scenario.setMaxSuppliesAllowed(6);
        scenario.setTotalTimeLimitSeconds(180);
        scenario.setXpReward(100);
        scenario.setCoinReward(50);
        scenario.setDifficulty(2);
        scenario.setUnlocked(true);

        List<EmergencySupply> supplies = createFireSupplies();
        scenario.setAvailableSupplies(supplies);

        createFireSteps(scenario);

        return scenario;
    }

    private List<EmergencySupply> createTyphoonSupplies() {
        List<EmergencySupply> supplies = new ArrayList<>();

        supplies.add(new EmergencySupply("1", "Flashlight", "Essential during power outages", "", 1, 10, true, "Lighting"));
        supplies.add(new EmergencySupply("2", "First Aid Kit", "Critical for injuries from debris", "", 2, 10, true, "Medical"));
        supplies.add(new EmergencySupply("3", "Water Bottle (3-day supply)", "Stay hydrated", "", 3, 10, true, "Food & Water"));
        supplies.add(new EmergencySupply("4", "Battery-powered Radio", "Weather updates and official advisories", "", 1, 9, true, "Communication"));
        supplies.add(new EmergencySupply("5", "Emergency Blanket", "Protection from cold and dampness", "", 1, 8, true, "Shelter"));
        supplies.add(new EmergencySupply("6", "Duct Tape", "Seal windows and secure loose items", "", 0, 8, true, "Tools"));
        supplies.add(new EmergencySupply("7", "Important Documents", "ID, insurance, medical info (waterproof)", "", 0, 7, true, "Documents"));
        supplies.add(new EmergencySupply("8", "Cell Phone Charger", "Keep phone powered for emergencies", "", 1, 7, true, "Communication"));
        supplies.add(new EmergencySupply("9", "Canned Food", "Non-perishable food supply", "", 2, 6, true, "Food & Water"));
        supplies.add(new EmergencySupply("10", "Whistle", "Signal for help if trapped", "", 0, 6, true, "Signaling"));
        supplies.add(new EmergencySupply("11", "Portable Generator", "Power backup (fuel needed)", "", 15, 5, false, "Equipment"));
        supplies.add(new EmergencySupply("12", "Lawn Furniture", "Not essential - secure or bring inside", "", 5, -3, false, "Outdoor"));
        supplies.add(new EmergencySupply("13", "Electronics", "TV, gaming systems - not essential", "", 8, -5, false, "Electronics"));
        supplies.add(new EmergencySupply("14", "Heavy Tools", "Not needed for immediate survival", "", 10, -4, false, "Tools"));

        return supplies;
    }

    private List<EmergencySupply> createFloodSupplies() {
        List<EmergencySupply> supplies = new ArrayList<>();

        supplies.add(new EmergencySupply("1", "Flashlight", "Essential in dark conditions", "", 1, 10, true, "Lighting"));
        supplies.add(new EmergencySupply("2", "First Aid Kit", "Critical for injuries from debris", "", 2, 10, true, "Medical"));
        supplies.add(new EmergencySupply("3", "Water Bottle", "Clean drinking water supply", "", 1, 9, true, "Food & Water"));
        supplies.add(new EmergencySupply("4", "Waterproof Bag", "Keep documents and electronics dry", "", 0, 9, true, "Storage"));
        supplies.add(new EmergencySupply("5", "Whistle", "Signal for help if trapped", "", 0, 8, true, "Signaling"));
        supplies.add(new EmergencySupply("6", "Important Documents", "ID, insurance, medical info (waterproof)", "", 0, 8, true, "Documents"));
        supplies.add(new EmergencySupply("7", "Cell Phone", "Emergency communication", "", 1, 7, true, "Communication"));
        supplies.add(new EmergencySupply("8", "Emergency Blanket", "Stay warm if wet", "", 1, 7, true, "Shelter"));
        supplies.add(new EmergencySupply("9", "Heavy Toolbox", "Not essential - too heavy", "", 8, -4, false, "Tools"));
        supplies.add(new EmergencySupply("10", "Television", "Not essential - heavy and useless", "", 10, -5, false, "Electronics"));
        supplies.add(new EmergencySupply("11", "Gaming Console", "Completely unnecessary", "", 5, -3, false, "Electronics"));
        supplies.add(new EmergencySupply("12", "Laptop", "Not essential - heavy and valuable", "", 4, -4, false, "Electronics"));

        return supplies;
    }

    private List<EmergencySupply> createFireSupplies() {
        List<EmergencySupply> supplies = new ArrayList<>();

        supplies.add(new EmergencySupply("1", "Flashlight", "Navigate through smoke", "", 1, 10, true, "Lighting"));
        supplies.add(new EmergencySupply("2", "Wet Cloth", "Cover mouth for smoke filtration", "", 0, 10, true, "Protection"));
        supplies.add(new EmergencySupply("3", "First Aid Kit", "Treat burns and injuries", "", 2, 9, true, "Medical"));
        supplies.add(new EmergencySupply("4", "Cell Phone", "Call emergency services once safe", "", 1, 9, true, "Communication"));
        supplies.add(new EmergencySupply("5", "Whistle", "Signal for help if trapped", "", 0, 8, true, "Signaling"));
        supplies.add(new EmergencySupply("6", "Important Documents", "ID and medical info (if nearby)", "", 0, 7, true, "Documents"));
        supplies.add(new EmergencySupply("7", "Laptop", "Not essential - heavy and not worth risk", "", 4, -5, false, "Electronics"));
        supplies.add(new EmergencySupply("8", "Electronics", "TV, gaming systems - not essential", "", 8, -4, false, "Electronics"));
        supplies.add(new EmergencySupply("9", "Jewelry", "Valuable but not worth risk", "", 1, -3, false, "Personal"));
        supplies.add(new EmergencySupply("10", "Large Bag", "Will slow you down", "", 3, -4, false, "Storage"));

        return supplies;
    }
}
