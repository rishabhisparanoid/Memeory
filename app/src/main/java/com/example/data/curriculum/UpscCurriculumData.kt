package com.example.data.curriculum

import com.example.R
import com.example.data.model.BarPoint
import com.example.data.model.ChartSpec
import com.example.data.model.CountryNewsItem
import com.example.data.model.CurrentAffair
import com.example.data.model.DonutSlice
import com.example.data.model.GlobeCountry
import com.example.data.model.MemeOverlayStyle
import com.example.data.model.QuizQuestion
import com.example.data.model.TrendPoint

object UpscCurriculumData {

    val examOptions = listOf(
        "UPSC CSE",
        "UPPCS",
        "BPSC",
        "CAPF AC",
        "CDS",
        "EPFO",
        "RAS",
        "MPSC",
    )

    val currentAffairs: List<CurrentAffair> = listOf(
        CurrentAffair(
            id = "rbi_mpc_inflation_2026",
            title = "RBI MPC Holds Repo Rate & Liquidity Stance",
            paper = "Intermediate",
            topicTag = "Economy • Monetary Policy",
            dateLabel = "Today • Economy",
            readTimeMinutes = 3,
            memeTopCaption = "me swearing the rbi repo rate cut finally drops this friday",
            memeBottomCaption = "nothing ever happens. (6.50% held again)",
            memeTemplateName = "Chud",
            memeImageRes = R.drawable.meme_gus_not_same,
            memeMediaUrl = "https://media1.tenor.com/m/gMELs8rtG1wAAAAC/nothing-ever-happens-chud.gif",
            isAnimatedGif = true,
            memeSourcePage = "memeory.economy",
            memeOverlayStyle = MemeOverlayStyle.REELS_POV_HEADER,
            memeEmojiScene = "🦉☂️📉",
            summary = "The Monetary Policy Committee (MPC) kept the policy repo rate steady while calibrating Cash Reserve Ratio (CRR) liquidity buffers to balance 4% CPI headline inflation targeting with GDP growth momentum.",
            upscRelevance = "Prelims favorite: MPC composition (6 members, RBI Governor has casting vote), CPI Combined (NSO) vs WPI, and CRR/SLR liquidity tools.",
            keyPoints = listOf(
                "Statutory basis: Section 45ZB of the RBI Act, 1934 (amended 2016).",
                "Inflation target band: 4% (+/- 2%) CPI Combined published by NSO.",
                "Repo rate is the rate at which RBI lends short-term funds to banks against G-Secs.",
                "Food inflation volatility affects headline CPI faster than core inflation."
            ),
            chartSpec = ChartSpec.TrendLine(
                title = "Headline CPI vs RBI 4% Target Band",
                subtitle = "Quarterly retail inflation trajectory (%)",
                unit = "%",
                points = listOf(
                    TrendPoint("Q1", 5.1f),
                    TrendPoint("Q2", 4.8f),
                    TrendPoint("Q3", 5.4f),
                    TrendPoint("Q4", 4.6f),
                    TrendPoint("Q1*", 4.2f),
                    TrendPoint("Q2*", 4.0f),
                ),
                targetValue = 4.0f,
                targetLabel = "RBI Target (4%)"
            ),
            xpReward = 25L
        ),
        CurrentAffair(
            id = "parliament_committee_bills_2026",
            title = "Parliamentary Standing Committees & Legislative Scrutiny",
            paper = "Intermediate",
            topicTag = "Polity • Committees",
            dateLabel = "Today • Polity",
            readTimeMinutes = 4,
            memeTopCaption = "when i check how many overhaul bills skipped standing committee review",
            memeBottomCaption = "how i imagine the floor whip running lok sabha:",
            memeTemplateName = "Dictator Mbappe",
            memeImageRes = R.drawable.meme_dictator_mbappe,
            memeMediaUrl = "https://media1.tenor.com/m/ma089lQfBbsAAAAC/mbappe.gif",
            isAnimatedGif = true,
            memeSourcePage = "memeory.polity",
            memeOverlayStyle = MemeOverlayStyle.TOP_BOTTOM_CLASSIC,
            memeEmojiScene = "⚖️📚🦉",
            summary = "Recent winter session debates spotlighted why referring complex technology, criminal justice, and fiscal bills to Departmentally Related Standing Committees (DRSCs) improves legislative quality and bipartisan consensus.",
            upscRelevance = "Intermediate high-yield Polity & Mains: 24 DRSCs (16 Lok Sabha + 8 Rajya Sabha), Money Bill vs Financial Bill Art. 110/117, and Joint Sitting (Art. 108).",
            keyPoints = listOf(
                "24 DRSCs each have 31 members: 21 from Lok Sabha, 10 from Rajya Sabha.",
                "Ministers cannot be members of Parliamentary Standing Committees.",
                "Committee recommendations are persuasive/advisory, not binding on Parliament.",
                "No Joint Sitting (Article 108) is permitted for Constitutional Amendment Bills (Art. 368)."
            ),
            chartSpec = ChartSpec.BarSeries(
                title = "Bills Referred to Committees (%)",
                subtitle = "Lok Sabha sessions comparative scrutiny share",
                unit = "%",
                bars = listOf(
                    BarPoint("14th LS", 60f),
                    BarPoint("15th LS", 71f, highlight = true),
                    BarPoint("16th LS", 25f),
                    BarPoint("17th LS", 16f),
                    BarPoint("18th LS*", 28f, highlight = true),
                )
            ),
            xpReward = 25L
        ),
        CurrentAffair(
            id = "cop_clean_energy_2026",
            title = "India's 500 GW Non-Fossil Energy & Green Grid Push",
            paper = "Easy",
            topicTag = "Environment • Climate",
            dateLabel = "Yesterday • Environment",
            readTimeMinutes = 3,
            memeTopCaption = "me reading old coal forecasts vs 500 gw solar + battery targets",
            memeBottomCaption = "my clean grid notes finally waking up: we're so back",
            memeTemplateName = "Clean Grid",
            memeImageRes = R.drawable.meme_two_guys_bus,
            memeMediaUrl = "https://media1.tenor.com/m/JFBGlDSduLQAAAAC/weareback-wereback.gif",
            isAnimatedGif = true,
            memeSourcePage = "memeory.climate",
            memeOverlayStyle = MemeOverlayStyle.WHISPER_REACTION,
            memeEmojiScene = "🌍☀️💨",
            summary = "India accelerated grid-scale battery storage, offshore wind viability gap funding, and PM Surya Ghar rooftop solar installations toward the COP Panchamrit pledge of 500 GW non-fossil capacity by 2030.",
            upscRelevance = "Core Environment & Economy foundation: Panchamrit 5-point climate pledge, International Solar Alliance (ISA), Green Energy Corridor, and Carbon Credit Trading Scheme.",
            keyPoints = listOf(
                "Panchamrit target: 500 GW non-fossil fuel capacity & 50% energy from renewables by 2030.",
                "Net-Zero commitment year for India: 2070.",
                "Solar leads India's renewable mix, followed by wind, large hydro, and bio-power.",
                "Green Hydrogen Mission targets 5 MMT annual production capacity by 2030."
            ),
            chartSpec = ChartSpec.DonutSplit(
                title = "India Non-Fossil Installed Mix",
                subtitle = "Share across clean power sources (%)",
                unit = "%",
                slices = listOf(
                    DonutSlice("Solar", 46f, 0),
                    DonutSlice("Wind", 24f, 1),
                    DonutSlice("Large Hydro", 23f, 2),
                    DonutSlice("Nuclear/Bio", 7f, 3),
                )
            ),
            xpReward = 25L
        ),
        CurrentAffair(
            id = "isro_gaganyaan_lunar_2026",
            title = "ISRO Gaganyaan Crewed Tests & Bharatiya Antariksh Station",
            paper = "Hard",
            topicTag = "Sci-Tech • Space Tech",
            dateLabel = "Yesterday • Sci-Tech",
            readTimeMinutes = 3,
            memeTopCaption = "me watching isro autonomously dock two satellites on pocket change",
            memeBottomCaption = "absolute cinema.",
            memeTemplateName = "Absolute Cinema",
            memeImageRes = R.drawable.meme_absolute_cinema,
            memeMediaUrl = "https://media1.tenor.com/m/UNGgIJAFRL8AAAAC/cinema.gif",
            isAnimatedGif = true,
            memeSourcePage = "memeory.scitech",
            memeOverlayStyle = MemeOverlayStyle.TOP_BOTTOM_CLASSIC,
            memeEmojiScene = "🚀🌙🛰️",
            summary = "ISRO validated critical human-rated LVM3 abort systems, Vyommitra humanoid avionics, and docking experiments (SpaDeX) paving the way for Gaganyaan crewed flight and the Bharatiya Antariksh Station (BAS).",
            upscRelevance = "UPSC Prelims staple: SpaDeX orbital docking, LVM3 cryogenic stage (C25), IN-SPACe private sector reforms, and Aditya-L1 at Lagrange Point 1.",
            keyPoints = listOf(
                "SpaDeX makes India the 4th country to master autonomous space docking.",
                "Human-rated HLVM3 includes a Crew Escape System (CES) for pad/ascent abort.",
                "Bharatiya Antariksh Station first module scheduled for 2028, full station by 2035.",
                "IN-SPACe acts as single-window regulator for non-government space startups."
            ),
            chartSpec = ChartSpec.BarSeries(
                title = "India Space Economy & Mission Milestones",
                subtitle = "Annual space startups & orbital launches index",
                unit = "pts",
                bars = listOf(
                    BarPoint("2021", 22f),
                    BarPoint("2022", 45f),
                    BarPoint("2023", 78f),
                    BarPoint("2024", 110f),
                    BarPoint("2025", 145f, highlight = true),
                    BarPoint("2026", 180f, highlight = true),
                )
            ),
            xpReward = 25L
        ),
        CurrentAffair(
            id = "imec_corridor_ir_2026",
            title = "IMEC Trade Corridor & Maritime Chokepoints",
            paper = "Hard",
            topicTag = "Global IR • Corridors",
            dateLabel = "2d ago • Global IR",
            readTimeMinutes = 4,
            memeTopCaption = "me insisting no new west-asia corridor opens this decade",
            memeBottomCaption = "imec routing mundra -> fujairah -> haifa -> piraeus in my atlas anyway:",
            memeTemplateName = "Chudjak",
            memeImageRes = R.drawable.meme_trade_offer,
            memeMediaUrl = "https://media1.tenor.com/m/wPF0LxJkKpoAAAAC/chud-chudjak.gif",
            isAnimatedGif = true,
            memeSourcePage = "memeory.global",
            memeOverlayStyle = MemeOverlayStyle.REELS_POV_HEADER,
            memeEmojiScene = "🚢🚆🌐",
            summary = "India, UAE, Saudi Arabia, EU, and the US reviewed green hydrogen pipelines, digital optical cables, and rail links under the India-Middle East-Europe Economic Corridor (IMEC) to cut transit times by up to 40%.",
            upscRelevance = "Hard map-based IR & Corridor synthesis: Mundra/Kandla -> Fujairah/Jebel Ali -> Riyadh -> Haifa -> Piraeus; compare with INSTC (Iran/Caspian) and BRI.",
            keyPoints = listOf(
                "Announced at the 2023 New Delhi G20 Summit under PGII framework.",
                "Two corridors: East Corridor (India to Arabian Gulf) & Northern Corridor (Gulf to Europe).",
                "Includes electricity grid, clean hydrogen pipeline, and high-speed data cable.",
                "Complements Chabahar/INSTC by diversifying India's westward trade routes."
            ),
            chartSpec = ChartSpec.BarSeries(
                title = "India-Europe Transit Time Comparison",
                subtitle = "Estimated cargo days by route",
                unit = "d",
                bars = listOf(
                    BarPoint("Cape Route", 38f),
                    BarPoint("Suez Sea", 24f),
                    BarPoint("INSTC", 22f),
                    BarPoint("IMEC", 14f, highlight = true),
                )
            ),
            xpReward = 25L
        ),
        CurrentAffair(
            id = "semiconductor_mission_2026",
            title = "India Semiconductor Mission & 28nm Fab Ecosystem",
            paper = "Intermediate",
            topicTag = "Sci-Tech • Semiconductors",
            dateLabel = "3d ago • Economy",
            readTimeMinutes = 3,
            memeTopCaption = "me separating dholera 28nm euv fabs from morigaon atmp packaging",
            memeBottomCaption = "an iq too high?",
            memeTemplateName = "An IQ Too High",
            memeImageRes = R.drawable.meme_iq_too_high,
            memeMediaUrl = "https://media1.tenor.com/m/NbPVxn_pjWoAAAAC/an-iq-too-high-raven.gif",
            isAnimatedGif = true,
            memeSourcePage = "memeory.scitech",
            memeOverlayStyle = MemeOverlayStyle.WHISPER_REACTION,
            memeEmojiScene = "💾⚡🏭",
            summary = "Under the ₹76,000 crore Semicon India programme, wafer fabrication in Dholera and ATMP packaging units in Sanand and Morigaon (Assam) entered construction to cut import dependence on mature-node automotive & telecom chips.",
            upscRelevance = "Intermediate Industrial Policy & Tech: Difference between Fab (front-end lithography) vs OSAT/ATMP (assembly, testing, packaging), and PLI fiscal support (50% capex).",
            keyPoints = listOf(
                "28nm-65nm mature nodes serve 70%+ of automotive, EV, defense, and power demand.",
                "Assam's Morigaon ATMP facility marks Northeast India's anchor electronics hub.",
                "Chip-to-Startup (C2S) programme trains 85,000 VLSI engineers across universities.",
                "Critical minerals (Gallium, Germanium, Silicon) tie directly to National Critical Mineral Mission."
            ),
            chartSpec = ChartSpec.DonutSplit(
                title = "Global Fab Capacity Share",
                subtitle = "Semiconductor manufacturing distribution (%)",
                unit = "%",
                slices = listOf(
                    DonutSlice("Taiwan/KR", 40f, 0),
                    DonutSlice("China", 24f, 1),
                    DonutSlice("Japan/EU", 22f, 2),
                    DonutSlice("US/India+", 14f, 3),
                )
            ),
            xpReward = 25L
        ),
        CurrentAffair(
            id = "care_economy_demographic_2026",
            title = "Women's Workforce Participation & Care Economy Dividend",
            paper = "Easy",
            topicTag = "Society • Care Economy",
            dateLabel = "4d ago • Society",
            readTimeMinutes = 3,
            memeTopCaption = "when i used to skip unpaid caregiving in my economy notes",
            memeBottomCaption = "realizing creche infra unlocks our whole female lfpr dividend:",
            memeTemplateName = "Bell Curve",
            memeImageRes = R.drawable.meme_bell_curve,
            memeMediaUrl = "https://i.imgflip.com/8tw3vb.png",
            isAnimatedGif = false,
            memeSourcePage = "memeory.society",
            memeOverlayStyle = MemeOverlayStyle.WHISPER_REACTION,
            memeEmojiScene = "👩‍💼📊🏡",
            summary = "Latest Periodic Labour Force Survey (PLFS) trends highlight rising female LFPR alongside urgent need for urban creches, safe transit, and formal recognition of the Care Economy before India's demographic window narrows.",
            upscRelevance = "Easy Society & Inclusive Growth foundation: PLFS Usual Status vs Current Weekly Status, Palna Scheme (Mission Shakti), and Time-Use Survey (MoSPI).",
            keyPoints = listOf(
                "PLFS is released by National Statistical Office (NSO) under MoSPI.",
                "Time-Use Survey quantifies unpaid domestic and caregiving work.",
                "Palna scheme provides daycare creche facilities under Mission Shakti.",
                "Care economy investments generate high female employment elasticity."
            ),
            chartSpec = ChartSpec.TrendLine(
                title = "Female LFPR Trend (PLFS 15+ yrs)",
                subtitle = "Percentage participation over recent survey cycles",
                unit = "%",
                points = listOf(
                    TrendPoint("18-19", 24.5f),
                    TrendPoint("19-20", 30.0f),
                    TrendPoint("20-21", 32.5f),
                    TrendPoint("21-22", 32.8f),
                    TrendPoint("22-23", 37.0f),
                    TrendPoint("23-24", 41.7f),
                ),
                targetValue = 50.0f,
                targetLabel = "2030 Target (50%)"
            ),
            xpReward = 25L
        ),
        CurrentAffair(
            id = "digital_public_infra_upi_2026",
            title = "India Stack & Global DPI Adoption Across Global South",
            paper = "Easy",
            topicTag = "Governance • India Stack",
            dateLabel = "5d ago • Governance",
            readTimeMinutes = 3,
            memeTopCaption = "when you pay with upi qr abroad while swift wires charge 4%",
            memeBottomCaption = "my india stack notes carrying my entire governance prep:",
            memeTemplateName = "Gucci Morty",
            memeImageRes = R.drawable.meme_gucci_morty,
            memeMediaUrl = "https://media1.tenor.com/m/Wg51O7Pm7uAAAAAC/morty-gucci.gif",
            isAnimatedGif = true,
            memeSourcePage = "memeory.economy",
            memeOverlayStyle = MemeOverlayStyle.REELS_POV_HEADER,
            memeEmojiScene = "📱💸🌏",
            summary = "Over 10 countries have signed MoUs with NPCI International or adopted modular Open-Source Digital Public Infrastructure (MOSIP, UPI, ONDC, Account Aggregator) as a low-cost alternative to proprietary payment silos.",
            upscRelevance = "Easy Governance & IR cornerstone: 3 layers of India Stack (Identity-Aadhaar, Payments-UPI, Data Empowerment-DEPA/AA), ONDC unbundling e-commerce.",
            keyPoints = listOf(
                "UPI processes over 14+ billion real-time monthly transactions.",
                "Account Aggregator (AA) framework enables consent-based financial data sharing.",
                "Global DPI Repository (GDPIR) was launched during India's G20 Presidency.",
                "UPI linkages active with Singapore (PayNow), UAE, France, Mauritius, Sri Lanka, Nepal."
            ),
            chartSpec = ChartSpec.BarSeries(
                title = "Monthly UPI Volume Growth",
                subtitle = "Billions of transactions per month",
                unit = "B",
                bars = listOf(
                    BarPoint("2021", 4.2f),
                    BarPoint("2022", 7.8f),
                    BarPoint("2023", 12.0f),
                    BarPoint("2024", 15.4f),
                    BarPoint("2025", 17.8f, highlight = true),
                    BarPoint("2026", 20.1f, highlight = true),
                )
            ),
            xpReward = 25L
        ),
        CurrentAffair(
            id = "article_39b_state_property_2026",
            title = "SC 9-Judge Ruling on Article 39(b) & Private Property",
            paper = "Hard",
            topicTag = "Polity • Fundamental Rights",
            dateLabel = "Today • Supreme Court",
            readTimeMinutes = 4,
            memeTopCaption = "when i read art. 39(b) assuming the state can seize any private land",
            memeBottomCaption = "my polity notes quoting the 9-judge sc bench: 'this ain't no state property'",
            memeTemplateName = "State Property",
            memeImageRes = R.drawable.meme_state_property,
            memeMediaUrl = "https://media1.tenor.com/m/lb5NdhhFACcAAAAC/state-property-private-property.gif",
            isAnimatedGif = true,
            memeSourcePage = "memeory.polity",
            memeOverlayStyle = MemeOverlayStyle.REELS_POV_HEADER,
            memeEmojiScene = "⚖️🏛️📜",
            summary = "A 9-judge Constitution Bench of the Supreme Court clarified that privately owned property does not automatically become a 'material resource of the community' under Article 39(b) unless scarcity, impact, and public necessity justify state distribution.",
            upscRelevance = "Hard Constitutional Jurisprudence: Balance between DPSP (Part IV, Art. 39(b)), Article 31C protection, and Right to Property under Article 300A (44th Amendment, 1978).",
            keyPoints = listOf(
                "44th Constitutional Amendment Act (1978) shifted Right to Property from Art. 31 to Art. 300A.",
                "Article 39(b) directs State to distribute material resources for the common good.",
                "SC emphasized context-specific scarcity and public-interest tests rather than blanket nationalization.",
                "Art. 300A guarantees no person shall be deprived of property save by authority of law."
            ),
            chartSpec = ChartSpec.BarSeries(
                title = "Property Jurisprudence Benchmarks",
                subtitle = "Constitution Bench strength on Art. 31C & 39(b) milestones",
                unit = "J",
                bars = listOf(
                    BarPoint("Kesavananda '73", 13f, highlight = true),
                    BarPoint("Ranganatha '77", 7f),
                    BarPoint("Minerva '80", 5f),
                    BarPoint("2024 Bench", 9f, highlight = true),
                )
            ),
            xpReward = 25L
        ),
        CurrentAffair(
            id = "unsc_g4_veto_reform_2026",
            title = "G4 Push for UNSC Permanent Seat & P5 Veto Deadlock",
            paper = "Hard",
            topicTag = "Global IR • UN Reforms",
            dateLabel = "Yesterday • Global IR",
            readTimeMinutes = 3,
            memeTopCaption = "when i ask in my ir essay why g4 still lacks a permanent unsc seat",
            memeBottomCaption = "charter art. 108 veto staring at me: 'somebody get these beggars out of here'",
            memeTemplateName = "Beggars Out",
            memeImageRes = R.drawable.meme_beggars_out,
            memeMediaUrl = "https://media1.tenor.com/m/e8wT4qAP6zwAAAAC/somebody-get-these-beggars-out-of-here-the-odyssey.gif",
            isAnimatedGif = true,
            memeSourcePage = "memeory.global",
            memeOverlayStyle = MemeOverlayStyle.TOP_BOTTOM_CLASSIC,
            memeEmojiScene = "🌐🏛️🕊️",
            summary = "India alongside Brazil, Germany, and Japan (G4) renewed demands for Text-Based Negotiations inside the UN Intergovernmental Negotiations (IGN) to expand permanent Security Council seats representing Africa, Latin America, and Asia.",
            upscRelevance = "Hard International Relations: UN Charter Article 108 amendment rule (2/3rd UNGA + all 5 permanent members), G4 vs Coffee Club ('Uniting for Consensus'), and Ezulwini Consensus.",
            keyPoints = listOf(
                "G4 nations (India, Brazil, Germany, Japan) mutually back each other for permanent UNSC seats.",
                "Uniting for Consensus (Coffee Club: Italy, Pakistan, Mexico, South Korea) opposes new permanent seats.",
                "Ezulwini Consensus demands 2 permanent seats with veto power for Africa.",
                "Article 108 grants any single P5 country veto power over UN Charter amendments."
            ),
            chartSpec = ChartSpec.DonutSplit(
                title = "Current UNSC 15-Seat Structure",
                subtitle = "Share of Security Council membership",
                unit = "Seats",
                slices = listOf(
                    DonutSlice("P5 Veto", 5f, 0),
                    DonutSlice("Asia/Africa E10", 5f, 1),
                    DonutSlice("Americas/EU E10", 5f, 2),
                )
            ),
            xpReward = 25L
        ),
        CurrentAffair(
            id = "one_health_amr_pmjay_2026",
            title = "National One Health Mission & Antimicrobial Resistance",
            paper = "Easy",
            topicTag = "Health • One Health",
            dateLabel = "Today • Health",
            readTimeMinutes = 3,
            memeTopCaption = "me after memorizing every red-line antibiotic & zoonotic vector",
            memeBottomCaption = "how i pull up to revise public health schemes:",
            memeTemplateName = "Pigeon Doctor",
            memeImageRes = R.drawable.meme_pigeon_doctor,
            memeMediaUrl = "https://media1.tenor.com/m/bTzaSMIALw0AAAAC/pigeon-doctor.gif",
            isAnimatedGif = true,
            memeSourcePage = "memeory.health",
            memeOverlayStyle = MemeOverlayStyle.REELS_POV_HEADER,
            memeEmojiScene = "🩺🕊️💊",
            summary = "India operationalized coordinated surveillance under the National One Health Mission uniting human health (ICMR), livestock (ICAR), and wildlife agencies to curb Antimicrobial Resistance (AMR) and zoonotic outbreaks alongside Ayushman Bharat PM-JAY.",
            upscRelevance = "Easy Social Sector & Sci-Tech: Red Line campaign on Schedule H1 antibiotics, PM-JAY ₹5 lakh/family secondary-tertiary cover, and One Health triad (Human + Animal + Ecosystem).",
            keyPoints = listOf(
                "One Health integrates human medicine, veterinary science, and environmental surveillance.",
                "PM-JAY covers 55+ crore beneficiaries (expanded to all seniors 70+) for ₹5 lakh annual care.",
                "Unregulated colistin/antibiotic use in poultry farming accelerates multi-drug resistant superbugs.",
                "Schedule H1 & Red Line Strip mark antibiotics requiring strict doctor prescription."
            ),
            chartSpec = ChartSpec.TrendLine(
                title = "Out-of-Pocket Health Spend Decline",
                subtitle = "Share of Total Health Expenditure in India (%)",
                unit = "%",
                points = listOf(
                    TrendPoint("2014", 62.6f),
                    TrendPoint("2017", 55.1f),
                    TrendPoint("2020", 47.1f),
                    TrendPoint("2022", 39.4f),
                    TrendPoint("2025*", 35.0f),
                ),
                targetValue = 30.0f,
                targetLabel = "NHP Goal (30%)"
            ),
            xpReward = 25L
        ),
        CurrentAffair(
            id = "privacy_telecom_act_2026",
            title = "Telecom Act 2023 Interception Rules & Right to Privacy",
            paper = "Intermediate",
            topicTag = "Polity • Privacy Art. 21",
            dateLabel = "2d ago • Polity",
            readTimeMinutes = 3,
            memeTopCaption = "me checking if telecom act 2023 sec 20 clears the puttaswamy privacy test",
            memeBottomCaption = "how i lock in listening to article 21 safeguards:",
            memeTemplateName = "Angry Bird Ear",
            memeImageRes = R.drawable.meme_angry_bird_ear,
            memeMediaUrl = "https://media1.tenor.com/m/ApKG4pa06cQAAAAC/red-hearing-peak.gif",
            isAnimatedGif = true,
            memeSourcePage = "memeory.polity",
            memeOverlayStyle = MemeOverlayStyle.WHISPER_REACTION,
            memeEmojiScene = "📡👂⚖️",
            summary = "New rules notified under Section 20 of the Telecommunications Act, 2023 formalize lawful interception authorizations and spectrum administrative allocation, putting spotlight back on Puttaswamy proportionality safeguards and DPDP Act 2023 exemptions.",
            upscRelevance = "Intermediate Polity & Governance: 9-judge K.S. Puttaswamy (2017) declaring Privacy an intrinsic part of Article 21; PUCL (1996) phone-tapping guidelines; Data Protection Board under DPDP Act 2023.",
            keyPoints = listOf(
                "Justice K.S. Puttaswamy (2017) established Right to Privacy under Article 21.",
                "Proportionality test: Legality, Legitimate State Aim, Necessity, and Procedural Safeguards.",
                "Telecom Act 2023 replaces the colonial Indian Telegraph Act, 1885.",
                "DPDP Act 2023 mandates explicit consent notices and penalties up to ₹250 crore for breaches."
            ),
            chartSpec = ChartSpec.BarSeries(
                title = "Digital Privacy Milestones Index",
                subtitle = "India telecom subscribers & digital ID scale (Crore)",
                unit = "Cr",
                bars = listOf(
                    BarPoint("Aadhaar", 138f, highlight = true),
                    BarPoint("Telecom", 119f),
                    BarPoint("Broadband", 94f, highlight = true),
                    BarPoint("5G Users", 25f),
                )
            ),
            xpReward = 25L
        ),
        CurrentAffair(
            id = "governor_art200_assent_2026",
            title = "Article 200 Governor Assent Timelines & Federalism",
            paper = "Intermediate",
            topicTag = "Polity • Federalism",
            dateLabel = "3d ago • Polity",
            readTimeMinutes = 3,
            memeTopCaption = "me reading art. 200 'shall not withhold assent' for the fifth time",
            memeBottomCaption = "when you still confuse it with art. 201 reservation — son 😭",
            memeTemplateName = "The Son",
            memeImageRes = R.drawable.meme_the_son,
            memeMediaUrl = "https://media1.tenor.com/m/ZSwMtFPvCioAAAAC/son-crine.gif",
            isAnimatedGif = true,
            memeSourcePage = "memeory.polity",
            memeOverlayStyle = MemeOverlayStyle.TOP_BOTTOM_CLASSIC,
            memeEmojiScene = "📜🏛️🤝",
            summary = "Supreme Court constitutional jurisprudence on Article 200 clarified that Governors act as symbolic heads who cannot indefinitely sit on State Bills—once a returned non-Money Bill is re-passed by the Assembly, the Governor must grant assent.",
            upscRelevance = "Intermediate Center-State Relations: Compare Governor options under Article 200/201 with President under Article 111; Sarkaria & Punchhi Commission recommendations.",
            keyPoints = listOf(
                "Article 200 gives Governor 3 explicit options: assent, return (non-Money bill), or reserve for President.",
                "First Proviso of Art. 200 says if re-passed with/without amendment, Governor 'shall not withhold assent'.",
                "Governor MUST reserve bills that endanger the position of the State High Court.",
                "Sarkaria & Punchhi Commissions recommended fixed 6-month timelines for bill decisions."
            ),
            chartSpec = ChartSpec.DonutSplit(
                title = "Governor vs President Bill Powers",
                subtitle = "Constitutional scrutiny pathways",
                unit = "Paths",
                slices = listOf(
                    DonutSlice("Assent (Art. 200)", 45f, 0),
                    DonutSlice("Return Once", 30f, 1),
                    DonutSlice("Pres. Art. 201", 25f, 2),
                )
            ),
            xpReward = 25L
        ),
        CurrentAffair(
            id = "census_delimitation_freeze_2026",
            title = "Decennial Census, 84th Amendment & 2026 Delimitation",
            paper = "Intermediate",
            topicTag = "Society • Demographics",
            dateLabel = "4d ago • Society",
            readTimeMinutes = 3,
            memeTopCaption = "when i realize i'm still quoting 2011 census numbers for 2026 delimitation",
            memeBottomCaption = "me writing my mains essay anyway — folk 😭😭😭😭",
            memeTemplateName = "Folk",
            memeImageRes = R.drawable.meme_folk,
            memeMediaUrl = "https://media1.tenor.com/m/_ZER6eil4zUAAAAC/folk-druski.gif",
            isAnimatedGif = true,
            memeSourcePage = "memeory.society",
            memeOverlayStyle = MemeOverlayStyle.TOP_BOTTOM_CLASSIC,
            memeEmojiScene = "🗺️👥📊",
            summary = "With India's Total Fertility Rate dipping to 2.0 (NFHS-5) and upcoming Census preparations linking directly to the 106th Amendment (33% Women's Reservation) and post-2026 Lok Sabha delimitation, northern vs southern population divergence is central to federal fairness.",
            upscRelevance = "Intermediate Polity & Society: Census Act 1948 (Union List Entry 69), Article 82 Delimitation Commission, 84th Amendment (2001) freeze until first Census after 2026.",
            keyPoints = listOf(
                "84th Amendment (2001) froze state-wise Lok Sabha seats until the first Census published after 2026.",
                "106th Amendment (Nari Shakti Vandan Adhiniyam) takes effect after next Census + Delimitation.",
                "15th & 16th Finance Commissions balanced population weight (15%) with Demographic Performance (12.5%).",
                "Delimitation Commission orders cannot be questioned in any court of law (Art. 329)."
            ),
            chartSpec = ChartSpec.TrendLine(
                title = "India Total Fertility Rate (TFR)",
                subtitle = "Children per woman vs 2.1 replacement rate",
                unit = "TFR",
                points = listOf(
                    TrendPoint("NFHS-2", 2.9f),
                    TrendPoint("NFHS-3", 2.7f),
                    TrendPoint("NFHS-4", 2.2f),
                    TrendPoint("NFHS-5", 2.0f),
                ),
                targetValue = 2.1f,
                targetLabel = "Replacement (2.1)"
            ),
            xpReward = 25L
        ),
        CurrentAffair(
            id = "india_ai_esg_verity_2026",
            title = "IndiaAI Mission, Deepfake Rules & Anti-Greenwashing",
            paper = "Easy",
            topicTag = "Sci-Tech • AI & ESG",
            dateLabel = "4d ago • Tech",
            readTimeMinutes = 3,
            memeTopCaption = "when i spot '100% net-zero' on an unaudited sustainability report",
            memeBottomCaption = "me checking sebi brsr core & ccpa rules — it's verity bro",
            memeTemplateName = "Verity",
            memeImageRes = R.drawable.meme_verity,
            memeMediaUrl = "https://media1.tenor.com/m/-81qkr9-5lgAAAAC/verity-verity-monster.gif",
            isAnimatedGif = true,
            memeSourcePage = "memeory.tech",
            memeOverlayStyle = MemeOverlayStyle.WHISPER_REACTION,
            memeEmojiScene = "🤖🌿🔍",
            summary = "MeitY scaled GPU compute clusters under the ₹10,372 crore IndiaAI Mission while SEBI BRSR Core and CCPA Guidelines tightened verification against corporate 'greenwashing' and undisclosed synthetic deepfake media.",
            upscRelevance = "Easy Sci-Tech & Environment: 7 pillars of IndiaAI Mission, IT Rules 2021 Rule 3(1)(b) deepfake takedown within 24–36h, SEBI BRSR Core, and Bletchley/GPAI declarations.",
            keyPoints = listOf(
                "IndiaAI Mission funds 10,000+ GPUs via public-private partnership & AIKosha datasets.",
                "CCPA Greenwashing Guidelines prohibit vague unverified claims like '100% Eco-Friendly'.",
                "SEBI BRSR Core requires third-party assurance of ESG metrics for top listed firms.",
                "India chaired Global Partnership on Artificial Intelligence (GPAI) New Delhi declaration."
            ),
            chartSpec = ChartSpec.DonutSplit(
                title = "IndiaAI Mission Pillars Focus",
                subtitle = "Capital allocation across core compute & safety (%)",
                unit = "%",
                slices = listOf(
                    DonutSlice("AI Compute GPU", 44f, 0),
                    DonutSlice("AIKosha & Models", 28f, 1),
                    DonutSlice("Safety & Skills", 28f, 2),
                )
            ),
            xpReward = 25L
        ),
        CurrentAffair(
            id = "food_cpi_chilli_shock_2026",
            title = "Spices Board India, GI-Tagged Exports & Operation Greens",
            paper = "Easy",
            topicTag = "Agriculture • Spices & GI Tags",
            dateLabel = "5d ago • Agriculture",
            readTimeMinutes = 3,
            memeTopCaption = "me thinking spice export routes won't show up in my agriculture notes",
            memeBottomCaption = "guntur sannam & byadgi chilli dancing into my gi-tag syllabus:",
            memeTemplateName = "Chillin Chili",
            memeImageRes = R.drawable.meme_chilli,
            memeMediaUrl = "https://media1.tenor.com/m/eoDutSV3AsMAAAAC/dance-dance-move.gif",
            isAnimatedGif = true,
            memeSourcePage = "memeory.agriculture",
            memeOverlayStyle = MemeOverlayStyle.REELS_POV_HEADER,
            memeEmojiScene = "🌶️🚜🍅",
            summary = "India's spice export value chain relies on GI-tagged varieties such as Byadgi and Guntur Sannam regulated by Spices Board India, alongside Operation Greens (TOP-to-Total) logistics subsidies that curb post-harvest horticulture waste.",
            upscRelevance = "Easy Agriculture & Trade: Spices Board India (statutory body, HQ Kochi, Ministry of Commerce), Geographical Indication (GI) Registry under DPIIT, and Operation Greens (Ministry of Food Processing Industries).",
            keyPoints = listOf(
                "Spices Board India (HQ: Kochi) operates under the Spices Board Act, 1986.",
                "Byadgi (Karnataka), Guntur Sannam (Andhra), and Naga King Chilli hold GI tags.",
                "Operation Greens (MoFPI) stabilizes Tomato, Onion, and Potato (TOP) storage & rail freight.",
                "DPIIT registers GI tags under the Geographical Indications of Goods Act, 1999 (10-year validity)."
            ),
            chartSpec = ChartSpec.DonutSplit(
                title = "India Horticulture & Spice Value Mix",
                subtitle = "Major agri-export & TOP supply segments (%)",
                unit = "%",
                slices = listOf(
                    DonutSlice("Chillies & Spices", 38f, 0),
                    DonutSlice("TOP Crops", 32f, 1),
                    DonutSlice("Processed Agri", 19f, 2),
                    DonutSlice("Organic/GI", 11f, 3),
                )
            ),
            xpReward = 25L
        ),
    )

    val dailyQuizQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_mpc_1",
            affairId = "rbi_mpc_inflation_2026",
            paper = "Easy • Economy",
            sourceLabel = "Source: RBI Monetary Policy Bulletin & PIB",
            prompt = "Consider the following statements regarding the Monetary Policy Committee (MPC) of India:",
            statements = listOf(
                "1. It is a six-member statutory body constituted under the RBI Act, 1934.",
                "2. Its inflation target is measured using the Wholesale Price Index (WPI).",
                "3. The RBI Governor chairs the MPC and holds a second or casting vote in case of a tie."
            ),
            options = listOf(
                "1 and 2 only",
                "2 and 3 only",
                "1 and 3 only",
                "1, 2 and 3"
            ),
            correctIndex = 2,
            explanation = "Statements 1 and 3 are correct. Statement 2 is incorrect because the MPC targets Consumer Price Index (CPI) Combined inflation (4% +/- 2%), not WPI.",
            isFixedOptionOrder = true
        ),
        QuizQuestion(
            id = "pyq_2023_rbi_sterilization",
            affairId = "rbi_mpc_inflation_2026",
            paper = "Hard • Economy",
            sourceLabel = "Source: UPSC CSE Prelims 2023 • GS Paper-I (Official Set A)",
            pyqYear = 2023,
            prompt = "In the context of Indian economy, which one of the following is the primary purpose of 'Sterilization' conducted by the Reserve Bank of India (RBI)?",
            statements = listOf(
                "Linked to Current Affair: RBI liquidity & foreign capital inflow management."
            ),
            options = listOf(
                "Writing off non-performing assets on public sector bank balance sheets",
                "Conducting Open Market Operations to absorb excess liquidity from forex inflows",
                "Setting statutory minimum support prices for rabi foodgrains",
                "Replacing soiled currency notes with polymer banknotes"
            ),
            correctIndex = 1,
            explanation = "UPSC 2023 PYQ: Sterilization is the monetary action (primarily via Open Market Operations / Market Stabilisation Scheme) by which RBI offsets excess domestic money supply created when it buys foreign currency.",
            xpReward = 25L
        ),
        QuizQuestion(
            id = "q_drsc_2",
            affairId = "parliament_committee_bills_2026",
            paper = "Intermediate • Polity",
            sourceLabel = "Source: Lok Sabha Secretariat & PRS Legislative Research",
            prompt = "With reference to Departmentally Related Standing Committees (DRSCs) of Parliament, which statement is correct?",
            statements = listOf(
                "1. Union Cabinet Ministers are ex-officio members of their ministry's DRSC.",
                "2. Each of the 24 DRSCs comprises 31 members (21 Lok Sabha, 10 Rajya Sabha)."
            ),
            options = listOf(
                "1 only",
                "2 only",
                "Both 1 and 2",
                "Neither 1 nor 2"
            ),
            correctIndex = 1,
            explanation = "Statement 2 is correct. Statement 1 is incorrect because a Minister is NOT eligible to become a member of a Parliamentary Standing Committee.",
            isFixedOptionOrder = true
        ),
        QuizQuestion(
            id = "pyq_2024_money_bill",
            affairId = "parliament_committee_bills_2026",
            paper = "Hard • Polity",
            sourceLabel = "Source: UPSC CSE Prelims 2024 • GS Paper-I (Official Set A)",
            pyqYear = 2024,
            prompt = "With reference to the Parliament of India, consider the following statements regarding a Money Bill:",
            statements = listOf(
                "1. The Rajya Sabha can amend or reject a Money Bill within 14 days.",
                "2. Article 109 provides for the special procedure in respect of Money Bills.",
                "3. A Money Bill cannot be introduced in the Council of States (Rajya Sabha)."
            ),
            options = listOf(
                "1 and 2 only",
                "2 and 3 only",
                "1 and 3 only",
                "1, 2 and 3"
            ),
            correctIndex = 1,
            explanation = "UPSC 2024 PYQ: Statements 2 and 3 are correct. Under Article 109, Rajya Sabha cannot amend or reject a Money Bill; it can only make recommendations within 14 days.",
            xpReward = 25L,
            isFixedOptionOrder = true
        ),
        QuizQuestion(
            id = "q_cop_3",
            affairId = "cop_clean_energy_2026",
            paper = "Easy • Environment",
            sourceLabel = "Source: Ministry of New & Renewable Energy (MNRE) & UNFCCC",
            prompt = "Consider the following statements regarding India's climate pledges:",
            statements = listOf(
                "1. India aims to achieve Net-Zero carbon emissions by 2050.",
                "2. Green Hydrogen Mission targets 50 MMT annual production by 2026."
            ),
            options = listOf(
                "1 only",
                "2 only",
                "Both 1 and 2",
                "Neither 1 nor 2"
            ),
            correctIndex = 3,
            explanation = "Neither statement is correct. India's Net-Zero target year is 2070 (not 2050), and the Green Hydrogen Mission targets 5 MMT annual production by 2030.",
            isFixedOptionOrder = true
        ),
        QuizQuestion(
            id = "pyq_2023_green_hydrogen",
            affairId = "cop_clean_energy_2026",
            paper = "Intermediate • Environment",
            sourceLabel = "Source: UPSC CSE Prelims 2023 • GS Paper-I (Official Set A)",
            pyqYear = 2023,
            prompt = "Consider the following applications of Green Hydrogen:",
            statements = listOf(
                "1. It can be used directly as a fuel for internal combustion.",
                "2. It can be blended with natural gas and used as fuel for heat or power generation.",
                "3. It can be used in the hydrogen fuel cell to run vehicles."
            ),
            options = listOf(
                "Only one statement is correct",
                "Only two statements are correct",
                "All three statements are correct",
                "None of the statements are correct"
            ),
            correctIndex = 2,
            explanation = "UPSC 2023 PYQ: All three applications are valid under India's National Green Hydrogen Mission—direct H2-ICE combustion, NG blending, and Proton Exchange Membrane (PEM) fuel cell EVs.",
            xpReward = 25L,
            isFixedOptionOrder = true
        ),
        QuizQuestion(
            id = "q_isro_4",
            affairId = "isro_gaganyaan_lunar_2026",
            paper = "Intermediate • Sci-Tech",
            sourceLabel = "Source: ISRO Press Release & Department of Space",
            prompt = "In the context of Indian space missions, what is 'SpaDeX' primarily designed to demonstrate?",
            statements = listOf(
                "Key milestone toward Chandrayaan-4 sample return and Bharatiya Antariksh Station."
            ),
            options = listOf(
                "Deep-sea polymetallic nodule mining",
                "Solar corona spectroscopy at L2 point",
                "Reusable scramjet hypersonic cruise",
                "Autonomous orbital rendezvous and spacecraft docking"
            ),
            correctIndex = 3,
            explanation = "SpaDeX (Space Docking Experiment) demonstrates autonomous orbital rendezvous and docking needed for Chandrayaan-4 sample return and Bharatiya Antariksh Station."
        ),
        QuizQuestion(
            id = "pyq_2023_navic_gnss",
            affairId = "isro_gaganyaan_lunar_2026",
            paper = "Easy • Sci-Tech",
            sourceLabel = "Source: UPSC CSE Prelims 2023 • GS Paper-I (Official Set A)",
            pyqYear = 2023,
            prompt = "With reference to India's satellite navigation system NavIC (IRNSS), consider the following:",
            statements = listOf(
                "1. NavIC provides two services: Standard Positioning Service (SPS) and Restricted Service (RS).",
                "2. It covers India and a region extending up to 1,500 km beyond its borders."
            ),
            options = listOf(
                "1 only",
                "2 only",
                "Both 1 and 2",
                "Neither 1 nor 2"
            ),
            correctIndex = 2,
            explanation = "UPSC 2023 PYQ: Both statements are correct. NavIC uses geostationary and geosynchronous satellites providing SPS for civilians and encrypted RS for strategic users across India + 1,500 km.",
            xpReward = 25L,
            isFixedOptionOrder = true
        ),
        QuizQuestion(
            id = "q_imec_5",
            affairId = "imec_corridor_ir_2026",
            paper = "Hard • Global IR",
            sourceLabel = "Source: Ministry of External Affairs (MEA) & G20 PGII",
            prompt = "Arrange the major maritime/rail nodes along the India-Middle East-Europe Economic Corridor (IMEC) from East to West:",
            statements = listOf(
                "Nodes: Haifa, Mundra, Piraeus, Fujairah"
            ),
            options = listOf(
                "Fujairah -> Mundra -> Piraeus -> Haifa",
                "Mundra -> Fujairah -> Haifa -> Piraeus",
                "Mundra -> Haifa -> Fujairah -> Piraeus",
                "Mundra -> Fujairah -> Piraeus -> Haifa"
            ),
            correctIndex = 1,
            explanation = "IMEC ships from India's west coast (Mundra/Kandla) across the Arabian Sea to UAE (Fujairah/Jebel Ali), overland by rail via Saudi Arabia & Jordan to Haifa (Israel), and onward by sea to Piraeus (Greece)."
        ),
        QuizQuestion(
            id = "pyq_2022_g20_grouping",
            affairId = "digital_public_infra_upi_2026",
            paper = "Intermediate • Global IR",
            sourceLabel = "Source: UPSC CSE Prelims 2020/2022 • GS Paper-I (Official)",
            pyqYear = 2022,
            prompt = "In which one of the following groups are all four countries members of the G20?",
            statements = listOf(
                "Linked to Current Affair: Global DPI Repository & G20 Troika."
            ),
            options = listOf(
                "Australia, Canada, Malaysia and New Zealand",
                "Brazil, Iran, Saudi Arabia and Vietnam",
                "Indonesia, Japan, Singapore and South Korea",
                "Argentina, Mexico, South Africa and Turkey"
            ),
            correctIndex = 3,
            explanation = "UPSC PYQ: Argentina, Mexico, South Africa, and Turkey are all G20 members. Malaysia, New Zealand, Iran, Vietnam, and Singapore are not individual G20 members.",
            xpReward = 25L
        ),
        QuizQuestion(
            id = "q_dpi_6",
            affairId = "digital_public_infra_upi_2026",
            paper = "Easy • Governance",
            sourceLabel = "Source: NPCI & MeitY India Stack Documentation",
            prompt = "Which layer of India Stack enables consent-based, encrypted sharing of financial data between institutions?",
            statements = listOf(
                "Operates under RBI regulation without storing customer financial data itself."
            ),
            options = listOf(
                "Bharat Bill Payment System (BBPS)",
                "National Electronic Toll Collection",
                "Account Aggregator (AA) Framework",
                "Aadhaar Enabled Payment System (AePS)"
            ),
            correctIndex = 2,
            explanation = "The Account Aggregator (AA) framework acts as a consent broker in the Data Empowerment and Protection Architecture (DEPA) layer of India Stack."
        ),
        QuizQuestion(
            id = "pyq_2021_const_368",
            affairId = "parliament_committee_bills_2026",
            paper = "Hard • Polity",
            sourceLabel = "Source: UPSC CSE Prelims 2021 • GS Paper-I (Official)",
            pyqYear = 2021,
            prompt = "Which of the following is true regarding a Constitutional Amendment Bill under Article 368?",
            statements = listOf(
                "Linked to Current Affair: Parliamentary legislative procedures."
            ),
            options = listOf(
                "Prior permission of the President is mandatory before introduction",
                "A Joint Sitting under Article 108 can resolve a deadlock between the two Houses",
                "It can be introduced in either House of Parliament even by a Private Member",
                "The President may withhold assent to a passed Constitutional Amendment Bill"
            ),
            correctIndex = 2,
            explanation = "UPSC PYQ: Under Article 368, a Constitutional Amendment Bill can be introduced in either House by a Minister or a Private Member without prior Presidential recommendation, has no Joint Sitting provision, and the President MUST give assent (24th Amendment Act, 1971).",
            xpReward = 25L
        ),
        QuizQuestion(
            id = "pyq_2024_semicon_wafers",
            affairId = "semiconductor_mission_2026",
            paper = "Intermediate • Sci-Tech",
            sourceLabel = "Source: MeitY India Semiconductor Mission & UPSC Prelims Pattern",
            pyqYear = 2024,
            prompt = "With reference to semiconductor manufacturing, what distinguishes an 'OSAT / ATMP' facility from a 'Wafer Fab'?",
            statements = listOf(
                "Linked to Current Affair: Dholera Fab vs Sanand & Morigaon ATMP hubs."
            ),
            options = listOf(
                "OSAT/ATMP handles assembly, testing, marking, and packaging of diced silicon chips",
                "OSAT/ATMP mines raw quartz sand directly from riverbeds",
                "Wafer Fabs only design software compilers while OSAT prints EUV lithography",
                "ATMP facilities exclusively manufacture nuclear fuel rods"
            ),
            correctIndex = 0,
            explanation = "A Wafer Fab handles front-end photolithography and circuit etching on silicon wafers, whereas OSAT/ATMP handles back-end assembly, testing, marking, and packaging.",
            xpReward = 25L
        ),
        QuizQuestion(
            id = "pyq_2022_plfs_mospi",
            affairId = "care_economy_demographic_2026",
            paper = "Easy • Society",
            sourceLabel = "Source: MoSPI NSO & UPSC CSE Prelims Economy/Society",
            pyqYear = 2022,
            prompt = "Which Government of India organization conducts both the Periodic Labour Force Survey (PLFS) and the Time-Use Survey?",
            statements = listOf(
                "Linked to Current Affair: Care Economy & Female LFPR trends."
            ),
            options = listOf(
                "NITI Aayog Labour Cell",
                "National Statistical Office (NSO), MoSPI",
                "Reserve Bank of India (RBI)",
                "Registrar General and Census Commissioner"
            ),
            correctIndex = 1,
            explanation = "The National Statistical Office (NSO) under the Ministry of Statistics and Programme Implementation (MoSPI) releases both PLFS and India's Time-Use Survey."
        ),
        QuizQuestion(
            id = "q_art39b_300a",
            affairId = "article_39b_state_property_2026",
            paper = "Hard • Polity",
            sourceLabel = "Source: Supreme Court 9-Judge Bench (2024) & 44th Amendment",
            prompt = "With reference to the Right to Property and Article 39(b) in the Constitution of India, consider the following statements:",
            statements = listOf(
                "1. The 44th Constitutional Amendment Act, 1978 moved the Right to Property from Part III to Article 300A.",
                "2. All privately owned assets automatically qualify as 'material resources of the community' under Article 39(b).",
                "3. Article 300A protects persons from deprivation of property save by authority of law."
            ),
            options = listOf(
                "1 and 2 only",
                "2 and 3 only",
                "1 and 3 only",
                "1, 2 and 3"
            ),
            correctIndex = 2,
            explanation = "Statements 1 and 3 are correct. A 9-judge Supreme Court bench in 2024 held that private property does NOT automatically fall under 'material resources of the community' in Art. 39(b).",
            xpReward = 25L,
            isFixedOptionOrder = true
        ),
        QuizQuestion(
            id = "q_unsc_art108",
            affairId = "unsc_g4_veto_reform_2026",
            paper = "Hard • Global IR",
            sourceLabel = "Source: UN Charter Art. 108 & G4 Declaration",
            prompt = "Which grouping is known as the 'Coffee Club' (Uniting for Consensus) opposing the G4 bid for new permanent UNSC seats?",
            statements = listOf(
                "Linked to Current Affair: G4 Reforms & UN Charter Article 108."
            ),
            options = listOf(
                "India, Brazil, Germany, Japan",
                "Italy, Pakistan, Mexico, South Korea",
                "United States, United Kingdom, France, China",
                "Nigeria, Egypt, South Africa, Kenya"
            ),
            correctIndex = 1,
            explanation = "The 'Uniting for Consensus' (Coffee Club) led by Italy, Pakistan, Mexico, and South Korea opposes adding new permanent veto-wielding seats sought by the G4.",
            xpReward = 25L
        ),
        QuizQuestion(
            id = "q_onehealth_amr",
            affairId = "one_health_amr_pmjay_2026",
            paper = "Easy • Health",
            sourceLabel = "Source: Ministry of Health & Family Welfare (MoHFW)",
            prompt = "Why do antibiotic strips in India carry a vertical Red Line under the Red Line Campaign?",
            statements = listOf(
                "Linked to Current Affair: National One Health Mission & AMR."
            ),
            options = listOf(
                "To indicate the drug is reserved exclusively for veterinary cattle",
                "To mark cold-chain vaccines requiring sub-zero storage",
                "To identify Schedule H1 / prescription-only antimicrobials that must not be sold OTC",
                "To indicate 100% generic subsidy under Jan Aushadhi Kendras"
            ),
            correctIndex = 2,
            explanation = "The vertical Red Line warns consumers and pharmacists that the medicine is a prescription-only antibiotic (Schedule H/H1) to curb Antimicrobial Resistance (AMR).",
            xpReward = 20L
        ),
        QuizQuestion(
            id = "q_puttaswamy_telecom",
            affairId = "privacy_telecom_act_2026",
            paper = "Intermediate • Polity",
            sourceLabel = "Source: SC K.S. Puttaswamy (2017) & DPDP Act 2023",
            prompt = "Which landmark 9-judge Supreme Court judgment affirmed Privacy as an intrinsic Fundamental Right under Article 21?",
            statements = listOf(
                "Linked to Current Affair: Telecom Act 2023 & Proportionality Safeguards."
            ),
            options = listOf(
                "Justice K.S. Puttaswamy (Retd.) vs Union of India",
                "Shreya Singhal vs Union of India",
                "S.R. Bommai vs Union of India",
                "Kihoto Hollohan vs Zachillhu"
            ),
            correctIndex = 0,
            explanation = "A 9-judge Constitution Bench in Justice K.S. Puttaswamy vs Union of India (2017) unanimously held Right to Privacy to be protected under Article 21.",
            xpReward = 20L
        ),
        QuizQuestion(
            id = "q_food_cpi_spices",
            affairId = "food_cpi_chilli_shock_2026",
            paper = "Easy • Agriculture",
            sourceLabel = "Source: Spices Board India & MoFPI",
            prompt = "Which statutory board under the Ministry of Commerce and Industry promotes exports of GI-tagged chillies like Guntur Sannam and Byadgi?",
            statements = listOf(
                "Linked to Current Affair: Spices Board India, GI Tags & Operation Greens."
            ),
            options = listOf(
                "National Horticulture Board (NHB)",
                "Commission for Agricultural Costs and Prices (CACP)",
                "Food Safety and Standards Authority (FSSAI)",
                "Spices Board India (HQ: Kochi)"
            ),
            correctIndex = 3,
            explanation = "Spices Board India (headquartered in Kochi) is a statutory body under the Spices Board Act, 1986 and the Ministry of Commerce and Industry.",
            xpReward = 20L
        ),
    )

    val globeCountries: List<GlobeCountry> = listOf(
        GlobeCountry(
            id = "india",
            name = "India",
            isoCode = "IN",
            latDeg = 21.0f,
            lonDeg = 78.9f,
            region = "Neighbourhood",
            capital = "New Delhi",
            upscGroupings = listOf("QUAD", "BRICS+", "G20", "SCO", "ISA"),
            indiaRelationSummary = "Anchor of Global South diplomacy, Digital Public Infrastructure exports, and Indo-Pacific maritime security.",
            newsItems = listOf(
                CountryNewsItem("in1", "RBI Liquidity & Inflation Glide Path", "Headline CPI steadying toward 4% target band with resilient services exports.", "Easy • Economy", "4.0% Target"),
                CountryNewsItem("in2", "Dholera & Assam Semiconductor Push", "Domestic 28nm fab and ATMP packaging hubs accelerate electronics supply chain.", "Intermediate • Tech", "₹76k Cr"),
            ),
            upscTopics = listOf("Article 368 & Basic Structure", "Cooperative Federalism & 16th Finance Commission", "India Stack & ONDC")
        ),
        GlobeCountry(
            id = "usa",
            name = "United States",
            isoCode = "US",
            latDeg = 38.9f,
            lonDeg = -97.0f,
            region = "Europe & Americas",
            capital = "Washington, D.C.",
            upscGroupings = listOf("QUAD", "I2U2", "NATO", "G7", "AUKUS"),
            indiaRelationSummary = "Comprehensive Global Strategic Partnership driven by iCET (critical & emerging tech), defense co-production, and QUAD.",
            newsItems = listOf(
                CountryNewsItem("us1", "India-US iCET Semiconductor & Quantum Pact", "Joint supply chain resilience in defense jet engines, AI compute, and space.", "Hard • IR", "iCET 2.0"),
                CountryNewsItem("us2", "US Fed Rate Path & Emerging Market Flows", "Treasury yield shifts impact FPI inflows and rupee-dollar liquidity.", "Hard • Economy", "FPI Impact"),
            ),
            upscTopics = listOf("iCET & Foundational Defense Pacts (LEMOA, COMCASA, BECA)", "QUAD Indo-Pacific Maritime Domain Awareness", "Tariff & WTO Dispute Settlement")
        ),
        GlobeCountry(
            id = "china",
            name = "China",
            isoCode = "CN",
            latDeg = 35.8f,
            lonDeg = 104.1f,
            region = "Indo-Pacific",
            capital = "Beijing",
            upscGroupings = listOf("BRICS+", "SCO", "UNSC P5", "RCEP"),
            indiaRelationSummary = "Complex border & trade dynamics: LAC patrolling disengagement talks alongside high bilateral trade deficit in electronics & APIs.",
            newsItems = listOf(
                CountryNewsItem("cn1", "Critical Minerals Export Controls", "Gallium, germanium, and graphite curbs reshape global EV & chip supply chains.", "Hard • Trade", "70% Processing"),
                CountryNewsItem("cn2", "LAC Border Infrastructure & Diplomacy", "Working Mechanism for Consultation & Coordination (WMCC) maintains dialogue.", "Intermediate • IR", "LAC Buffer"),
            ),
            upscTopics = listOf("String of Pearls vs Necklace of Diamonds", "PLI Scheme & API Import Substitution", "Transboundary Rivers (Brahmaputra/Yarlung Tsangpo)")
        ),
        GlobeCountry(
            id = "russia",
            name = "Russia",
            isoCode = "RU",
            latDeg = 61.5f,
            lonDeg = 95.0f,
            region = "Europe & Americas",
            capital = "Moscow",
            upscGroupings = listOf("BRICS+", "SCO", "UNSC P5", "EAEU"),
            indiaRelationSummary = "Time-tested Special & Privileged Strategic Partnership spanning discounted crude imports, S-400/BrahMos defense, and Kudankulam nuclear reactors.",
            newsItems = listOf(
                CountryNewsItem("ru1", "Chennai-Vladivostok Maritime Corridor", "Eastern Maritime Corridor cuts shipping distance to Russian Far East by 40%.", "Intermediate • IR", "5,600 NM"),
                CountryNewsItem("ru2", "Rupee-Ruble & Third-Currency Trade", "Diversifying bilateral settlement mechanisms amid Western sanctions.", "Hard • Economy", "$65B+ Trade"),
            ),
            upscTopics = listOf("Northern Sea Route & Arctic Geopolitics", "INSTC Multimodal Corridor", "Defense Indigenization & Technology Transfer")
        ),
        GlobeCountry(
            id = "japan",
            name = "Japan",
            isoCode = "JP",
            latDeg = 36.2f,
            lonDeg = 138.2f,
            region = "Indo-Pacific",
            capital = "Tokyo",
            upscGroupings = listOf("QUAD", "G7", "RCEP", "SCRI"),
            indiaRelationSummary = "Key infrastructure & semiconductor ally funding Mumbai-Ahmedabad High-Speed Rail, Northeast connectivity, and Supply Chain Resilience Initiative.",
            newsItems = listOf(
                CountryNewsItem("jp1", "Semiconductor Equipment & Chip Pact", "Japanese lithography & specialty chemical firms partner with Indian fabs.", "Intermediate • Tech", "SCRI"),
                CountryNewsItem("jp2", "Indo-Pacific Oceans Initiative (IPOI)", "Joint maritime ecology and coast guard capacity building.", "Easy • IR", "QUAD Ally"),
            ),
            upscTopics = listOf("Supply Chain Resilience Initiative (India-Japan-Australia)", "ODA Loans & Bullet Train Tech Transfer", "Free and Open Indo-Pacific (FOIP)")
        ),
        GlobeCountry(
            id = "uae",
            name = "United Arab Emirates",
            isoCode = "AE",
            latDeg = 23.4f,
            lonDeg = 53.8f,
            region = "West Asia",
            capital = "Abu Dhabi",
            upscGroupings = listOf("BRICS+", "I2U2", "GCC", "IMEC"),
            indiaRelationSummary = "India's 3rd largest trading partner; CEPA free trade pact, UPI-Aani linkage, IIT Delhi Abu Dhabi campus, and IMEC gateway.",
            newsItems = listOf(
                CountryNewsItem("ae1", "India-UAE CEPA & Local Currency Settlement", "Non-oil bilateral trade surging past $85B with RuPay & UPI acceptance.", "Easy • IR", "CEPA"),
                CountryNewsItem("ae2", "IMEC Eastern Maritime Hub", "Fujairah and Jebel Ali ports anchor India-Gulf-Europe multimodal rail.", "Hard • Infra", "IMEC Node"),
            ),
            upscTopics = listOf("I2U2 Food Parks & Clean Energy", "Indian Diaspora & Remittances (Top Source)", "CEPA Rules of Origin")
        ),
        GlobeCountry(
            id = "saudi",
            name = "Saudi Arabia",
            isoCode = "SA",
            latDeg = 23.8f,
            lonDeg = 45.0f,
            region = "West Asia",
            capital = "Riyadh",
            upscGroupings = listOf("G20", "OPEC+", "GCC", "IMEC"),
            indiaRelationSummary = "Strategic Energy & Investment partner via Strategic Partnership Council; pivotal rail backbone of the IMEC corridor.",
            newsItems = listOf(
                CountryNewsItem("sa1", "Green Hydrogen & Grid Interconnectivity", "Joint feasibility studies for undersea clean power cable across Arabian Sea.", "Hard • Energy", "OSOWOG"),
                CountryNewsItem("sa2", "Vision 2030 & Indian Tech Talent", "Deepening IT, fintech, and refinery joint ventures.", "Intermediate • IR", "SPC Summit"),
            ),
            upscTopics = listOf("OPEC+ Crude Supply & India's Strategic Petroleum Reserves", "IMEC Overland Rail Spine", "West Asia De-escalation")
        ),
        GlobeCountry(
            id = "france",
            name = "France",
            isoCode = "FR",
            latDeg = 46.2f,
            lonDeg = 2.2f,
            region = "Europe & Americas",
            capital = "Paris",
            upscGroupings = listOf("EU", "NATO", "UNSC P5", "ISA"),
            indiaRelationSummary = "Horizon 2047 roadmap: Rafale/Scorpene defense co-development, International Solar Alliance co-founder, and first European country to adopt UPI.",
            newsItems = listOf(
                CountryNewsItem("fr1", "Small Modular Nuclear Reactors (SMRs)", "Civil nuclear & green hydrogen R&D cooperation under Horizon 2047.", "Hard • Energy", "Horizon 2047"),
                CountryNewsItem("fr2", "UPI Live at Eiffel Tower & Retail", "NPCI-Lyra partnership expands real-time rupee payments in Europe.", "Easy • FinTech", "UPI Global"),
            ),
            upscTopics = listOf("Strategic Autonomy in Multipolar World", "International Solar Alliance (ISA)", "Indian Ocean Region (IOR) Reunion Island Cooperation")
        ),
        GlobeCountry(
            id = "uk",
            name = "United Kingdom",
            isoCode = "GB",
            latDeg = 54.0f,
            lonDeg = -2.5f,
            region = "Europe & Americas",
            capital = "London",
            upscGroupings = listOf("G7", "NATO", "UNSC P5", "Commonwealth"),
            indiaRelationSummary = "Technology Security Initiative (TSI) & India-UK FTA negotiations focusing on services mobility, EV tariffs, and climate finance.",
            newsItems = listOf(
                CountryNewsItem("gb1", "Technology Security Initiative (TSI)", "Joint focus on telecoms (6G), critical minerals, and biotech.", "Intermediate • IR", "TSI"),
                CountryNewsItem("gb2", "Green Grids Initiative (OSOWOG)", "Co-leading global interconnected solar grid framework with India.", "Easy • Climate", "COP Legacy"),
            ),
            upscTopics = listOf("India-UK FTA Services & Mode 4 Mobility", "Carbon Border Adjustment Concerns", "Chagos / Indian Ocean Legal Precedents")
        ),
        GlobeCountry(
            id = "germany",
            name = "Germany",
            isoCode = "DE",
            latDeg = 51.1f,
            lonDeg = 10.4f,
            region = "Europe & Americas",
            capital = "Berlin",
            upscGroupings = listOf("EU", "G7", "NATO", "G4"),
            indiaRelationSummary = "India's largest EU trading partner; Green & Sustainable Development Partnership and G4 UNSC reform ally.",
            newsItems = listOf(
                CountryNewsItem("de1", "Skilled Visa & Green Hydrogen Corridor", "Expanded migration & mobility pact for Indian STEM professionals.", "Intermediate • IR", "G4 Reform"),
                CountryNewsItem("de2", "Green Urban Mobility Funding", "KfW & Metro rail clean transit financing across Indian cities.", "Easy • Infra", "€10B Pact"),
            ),
            upscTopics = listOf("G4 Bid for UNSC Permanent Seat", "EU Carbon Border Adjustment Mechanism (CBAM)", "India-EU Trade and Technology Council (TTC)")
        ),
        GlobeCountry(
            id = "israel",
            name = "Israel",
            isoCode = "IL",
            latDeg = 31.5f,
            lonDeg = 34.8f,
            region = "West Asia",
            capital = "Jerusalem",
            upscGroupings = listOf("I2U2", "IMEC"),
            indiaRelationSummary = "Precision agriculture (Centers of Excellence), water desalination, defense sensors, and Haifa port link in IMEC.",
            newsItems = listOf(
                CountryNewsItem("il1", "West Asia Conflict & Maritime Insurance", "Red Sea shipping rerouting raises freight & energy security risks.", "Hard • IR", "Chokepoints"),
                CountryNewsItem("il2", "Agri-Tech Micro-Irrigation Models", "Drip irrigation and drought-resilient seed partnerships in India.", "Easy • Agri", "30+ CoEs"),
            ),
            upscTopics = listOf("India's Balanced West Asia Policy (De-hyphenation)", "I2U2 Minilateralism", "Bab-el-Mandeb & Suez Chokepoint Risks")
        ),
        GlobeCountry(
            id = "ukraine",
            name = "Ukraine",
            isoCode = "UA",
            latDeg = 48.3f,
            lonDeg = 31.1f,
            region = "Europe & Americas",
            capital = "Kyiv",
            upscGroupings = listOf("Eastern Europe"),
            indiaRelationSummary = "India advocates 'Dialogue and Diplomacy' for peace, emphasizing UN Charter territorial integrity and global food/fertilizer stability.",
            newsItems = listOf(
                CountryNewsItem("ua1", "Black Sea Grain & Sunflower Oil Supply", "Global edible oil price volatility impacts India's import bill.", "Intermediate • Trade", "Food Security"),
                CountryNewsItem("ua2", "Peace Summit & Global South Mediation", "India's prime ministerial outreach positions Delhi as a bridge-builder.", "Intermediate • IR", "Diplomacy"),
            ),
            upscTopics = listOf("UN Charter & Sovereignty Principles", "Global Food & Fertilizer Inflation", "India's Multi-Alignment Doctrine")
        ),
        GlobeCountry(
            id = "australia",
            name = "Australia",
            isoCode = "AU",
            latDeg = -25.2f,
            lonDeg = 133.7f,
            region = "Indo-Pacific",
            capital = "Canberra",
            upscGroupings = listOf("QUAD", "AUKUS", "SCRI", "IPEF"),
            indiaRelationSummary = "ECTA trade agreement live, lithium & critical minerals partnership (KABIL), and Malabar naval exercises.",
            newsItems = listOf(
                CountryNewsItem("au1", "Lithium & Cobalt Supply Pact", "Khanij Bidesh India Ltd (KABIL) & Australian mines boost EV battery security.", "Intermediate • Tech", "Critical Minerals"),
                CountryNewsItem("au2", "2+2 Ministerial & Malabar Exercise", "Deepening anti-submarine warfare and Indo-Pacific surveillance.", "Easy • IR", "ECTA -> CECA"),
            ),
            upscTopics = listOf("India-Australia ECTA Zero-Duty Access", "Critical Minerals & Clean Energy", "QUAD Malabar Naval Interoperability")
        ),
        GlobeCountry(
            id = "singapore",
            name = "Singapore",
            isoCode = "SG",
            latDeg = 1.35f,
            lonDeg = 103.8f,
            region = "Indo-Pacific",
            capital = "Singapore",
            upscGroupings = listOf("ASEAN", "RCEP", "IPEF"),
            indiaRelationSummary = "Top FDI source into India, UPI-PayNow cross-border instant remittance pioneer, and Act East financial gateway.",
            newsItems = listOf(
                CountryNewsItem("sg1", "Semiconductor & Green Shipping Corridor", "Singapore's chip firms join India's ecosystem alongside green port fuels.", "Intermediate • Tech", "#1 FDI Source"),
                CountryNewsItem("sg2", "UPI-PayNow Real-Time Remittance", "Model for ASEAN cross-border QR payment interoperability.", "Easy • FinTech", "FinTech Link"),
            ),
            upscTopics = listOf("Malacca Strait Chokepoint", "Act East Policy & ASEAN Centrality", "DTAA & Capital Gains Norms")
        ),
        GlobeCountry(
            id = "indonesia",
            name = "Indonesia",
            isoCode = "ID",
            latDeg = -2.5f,
            lonDeg = 118.0f,
            region = "Indo-Pacific",
            capital = "Jakarta",
            upscGroupings = listOf("ASEAN", "G20", "BRICS+"),
            indiaRelationSummary = "Maritime neighbor across the Six-Degree Channel; Sabang port access, palm oil trade, and G20 Troika heritage.",
            newsItems = listOf(
                CountryNewsItem("id1", "Andaman-Sabang Maritime Connectivity", "Strengthening maritime domain awareness near Malacca & Sunda Straits.", "Hard • IR", "6° Channel"),
                CountryNewsItem("id2", "Crude Palm Oil & National Mission on Edible Oils", "Balancing import tariffs with domestic oilseed self-reliance.", "Easy • Agri", "NMEO-OP"),
            ),
            upscTopics = listOf("Andaman & Nicobar Strategic Tri-Service Command", "ASEAN-India Trade in Goods Agreement (AITIGA) Review", "Nickel & EV Supply Chain")
        ),
        GlobeCountry(
            id = "south_korea",
            name = "South Korea",
            isoCode = "KR",
            latDeg = 35.9f,
            lonDeg = 127.7f,
            region = "Indo-Pacific",
            capital = "Seoul",
            upscGroupings = listOf("IPEF", "G20+"),
            indiaRelationSummary = "CEPA upgrade talks, K9 Vajra defense co-production, and electronics/shipbuilding investment in India.",
            newsItems = listOf(
                CountryNewsItem("kr1", "Green Shipbuilding & Battery Tech", "Korean yards explore joint manufacturing under India's Maritime Vision.", "Intermediate • Tech", "K9 Vajra"),
            ),
            upscTopics = listOf("India-Korea CEPA Upgrade", "Korean Peninsula Security", "Electronics & EV Battery Tech")
        ),
        GlobeCountry(
            id = "bangladesh",
            name = "Bangladesh",
            isoCode = "BD",
            latDeg = 23.6f,
            lonDeg = 90.3f,
            region = "Neighbourhood",
            capital = "Dhaka",
            upscGroupings = listOf("BIMSTEC", "SAARC", "IORA"),
            indiaRelationSummary = "Longest land border (4,096 km); Neighbourhood First cornerstone with river water sharing, cross-border rail, and power grids.",
            newsItems = listOf(
                CountryNewsItem("bd1", "Teesta & Ganga Water Treaty Renewal", "1996 Ganga Water Treaty renewal talks ahead of 2026 milestone.", "Hard • IR", "4,096 km Border"),
                CountryNewsItem("bd2", "Akhaura-Agartala & Mongla Transit", "Reduces travel distance to India's Northeast states dramatically.", "Easy • Infra", "BIMSTEC"),
            ),
            upscTopics = listOf("Ganga Water Treaty 1996 & Teesta Dispute", "BBIN Motor Vehicles Agreement", "Chicken's Neck (Siliguri Corridor) Alternative Transit")
        ),
        GlobeCountry(
            id = "nepal",
            name = "Nepal",
            isoCode = "NP",
            latDeg = 28.3f,
            lonDeg = 84.1f,
            region = "Neighbourhood",
            capital = "Kathmandu",
            upscGroupings = listOf("BIMSTEC", "SAARC", "BBIN"),
            indiaRelationSummary = "Open border & Roti-Beti ties; 10,000 MW 10-year hydropower export pact and UPI cross-border QR adoption.",
            newsItems = listOf(
                CountryNewsItem("np1", "10,000 MW Hydropower Grid Pact", "Cross-border transmission lines integrate Nepal's clean hydro into India's grid.", "Easy • Energy", "10 GW Power"),
            ),
            upscTopics = listOf("1950 Treaty of Peace and Friendship", "Kalapani-Lipulekh-Limpiyadhura Border Talks", "BBIN Sub-Regional Power Trade")
        ),
        GlobeCountry(
            id = "sri_lanka",
            name = "Sri Lanka",
            isoCode = "LK",
            latDeg = 7.8f,
            lonDeg = 80.7f,
            region = "Neighbourhood",
            capital = "Colombo",
            upscGroupings = listOf("BIMSTEC", "IORA", "Colombo Security Conclave"),
            indiaRelationSummary = "SAGAR doctrine pillar: $4B+ Indian stabilization support, Trincomalee energy hub, and Palk Bay fishermen dialogue.",
            newsItems = listOf(
                CountryNewsItem("lk1", "Trincomalee Energy Hub & Grid Link", "Proposed HVDC power link and multi-product pipeline across Palk Strait.", "Intermediate • IR", "SAGAR"),
            ),
            upscTopics = listOf("Colombo Security Conclave (CSC)", "Katchatheevu & Palk Bay Fisheries", "Debt Sustainability & IMF Bailout")
        ),
        GlobeCountry(
            id = "brazil",
            name = "Brazil",
            isoCode = "BR",
            latDeg = -14.2f,
            lonDeg = -51.9f,
            region = "Global South",
            capital = "Brasilia",
            upscGroupings = listOf("BRICS+", "G20", "IBSA", "G4"),
            indiaRelationSummary = "G20 Troika partner (India-Brazil-South Africa), Global Biofuels Alliance founding pillar, and tropical forest conservation ally.",
            newsItems = listOf(
                CountryNewsItem("br1", "Global Biofuels Alliance (GBA)", "Scaling E20 ethanol blending & sustainable aviation fuel standards.", "Easy • Energy", "E20 Ethanol"),
                CountryNewsItem("br2", "Tropical Forests Forever Facility", "Global South climate finance push across COP & G20 summits.", "Intermediate • Env", "IBSA"),
            ),
            upscTopics = listOf("Global Biofuels Alliance", "IBSA Trilateral & UNSC Reform", "Mercosur-India PTA")
        ),
        GlobeCountry(
            id = "south_africa",
            name = "South Africa",
            isoCode = "ZA",
            latDeg = -30.5f,
            lonDeg = 22.9f,
            region = "Global South",
            capital = "Pretoria",
            upscGroupings = listOf("BRICS+", "G20", "IBSA", "AU"),
            indiaRelationSummary = "G20 Troika baton holder, Project Cheetah partner, and champion of African Union permanent G20 voice.",
            newsItems = listOf(
                CountryNewsItem("za1", "G20 Global South Continuity", "Carrying forward DPI, debt relief, and climate justice priorities.", "Easy • IR", "AU in G20"),
            ),
            upscTopics = listOf("African Union Permanent G20 Membership", "TRIPS Waiver & Affordable Pharma", "Project Cheetah Conservation")
        ),
        GlobeCountry(
            id = "egypt",
            name = "Egypt",
            isoCode = "EG",
            latDeg = 26.8f,
            lonDeg = 30.8f,
            region = "West Asia",
            capital = "Cairo",
            upscGroupings = listOf("BRICS+", "African Union"),
            indiaRelationSummary = "Strategic Partnership with Suez Canal Economic Zone investment for Indian green hydrogen and pharma hubs.",
            newsItems = listOf(
                CountryNewsItem("eg1", "Suez Canal Green Ammonia Zone", "Indian renewable firms secure land in Suez Canal Economic Zone.", "Hard • Energy", "Suez Hub"),
            ),
            upscTopics = listOf("Suez Canal Chokepoint Geopolitics", "India-Africa Outreach", "BRICS Expansion")
        ),
    )

    val globeRegions = listOf(
        "All",
        "Neighbourhood",
        "Indo-Pacific",
        "West Asia",
        "Europe & Americas",
        "Global South"
    )
}
