package com.example.domain.model

data class SubcategoryConfig(
    val id: String,
    val nameEn: String,
    val nameFa: String
)

data class DomainConfig(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val descriptionEn: String,
    val descriptionFa: String,
    val exampleIdeaEn: String,
    val exampleIdeaFa: String,
    val subcategories: List<SubcategoryConfig>,
    val recommendedTools: List<String>
)

data class DestinationToolConfig(
    val id: String,
    val name: String,
    val categoryEn: String,
    val categoryFa: String,
    val formattingNotes: String
)

data class AiAgentConfig(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val roleEn: String,
    val roleFa: String,
    val executionModelEn: String,
    val executionModelFa: String,
    val activatedWhenEn: String,
    val activatedWhenFa: String,
    val alwaysActive: Boolean
)

data class StarterTemplate(
    val id: String,
    val titleEn: String,
    val titleFa: String,
    val descriptionEn: String,
    val descriptionFa: String,
    val domainId: String,
    val subcategoryId: String,
    val destinationToolId: String,
    val detailLevel: DetailLevel,
    val outputLanguage: OutputLanguage,
    val templateTextEn: String,
    val templateTextFa: String,
    val tags: List<String>,
    val category: TemplateCategory = TemplateCategory.fromDomainId(domainId)
)

object PromptyarRegistry {

    val domains: List<DomainConfig> = listOf(
        DomainConfig(
            id = "image_art",
            nameEn = "Image Generation & Digital Art",
            nameFa = "تولید تصویر و هنر دیجیتال",
            descriptionEn = "Photorealistic renders, concept art, product visuals, editorial illustration.",
            descriptionFa = "رندر فوتورئال، کانسپت آرت، تصویرسازی محصول و ادیتوریال.",
            exampleIdeaEn = "Minimalist ceramic perfume bottle on wet volcanic stone with morning sunbeams",
            exampleIdeaFa = "بطری عطر سرامیکی مینیمال روی سنگ آتشفشانی مرطوب با پرتو نور صبحگاهی",
            recommendedTools = listOf("midjourney", "flux", "gemini"),
            subcategories = listOf(
                SubcategoryConfig("img_photo", "Product & Commercial Photography", "عکاسی محصول و تبلیغاتی"),
                SubcategoryConfig("img_concept", "Concept Art & Environment", "کانسپت آرت و محیط‌سازی"),
                SubcategoryConfig("img_editorial", "Editorial & Vector Illustration", "تصویرسازی ادیتوریال و وکتور"),
                SubcategoryConfig("img_portrait", "Portrait & Editorial Fashion", "پرتره و مد ادیتوریال"),
                SubcategoryConfig("img_3d", "Stylized 3D & Isometric Render", "رندر سه‌بعدی و ایزومتریک")
            )
        ),
        DomainConfig(
            id = "architecture",
            nameEn = "Architecture & Interior Design",
            nameFa = "معماری و طراحی داخلی",
            descriptionEn = "Architectural visualization, interior concepts, urban design, boards & CAD briefs.",
            descriptionFa = "تصویرسازی معماری، طراحی داخلی، طراحی شهری، شیت پرزانته و نقشه‌های فنی.",
            exampleIdeaEn = "Courtyard villa combining board-formed concrete, walnut louvers, and reflection pool",
            exampleIdeaFa = "ویلای حیاط مرکزی با ترکیب بتن اکسپوز، لوور چوب گردو و حوض بازتابی",
            recommendedTools = listOf("midjourney", "flux", "gemini", "claude"),
            subcategories = listOf(
                SubcategoryConfig("arch_vis", "Architectural Visualization", "تصویرسازی معماری (آرچ‌ویز)"),
                SubcategoryConfig("arch_interior", "Interior Design & Materials", "طراحی داخلی و متریال"),
                SubcategoryConfig("arch_urban", "Urban Design & Landscape", "طراحی شهری و منظر"),
                SubcategoryConfig("arch_board", "Presentation Boards & Diagrams", "شیت پرزانته و دیاگرام معماری"),
                SubcategoryConfig("arch_technical", "Technical Drawings & Specs", "نقشه‌کشی فنی و مشخصات اجرایی")
            )
        ),
        DomainConfig(
            id = "web_ui_ux",
            nameEn = "Web Design, UI/UX & Apps",
            nameFa = "طراحی وب، UI/UX و اپلیکیشن",
            descriptionEn = "Design systems, landing pages, SaaS dashboards, user journeys & prototypes.",
            descriptionFa = "دیزاین سیستم، لندینگ‌پیج، داشبورد SaaS، مسیر کاربر و پروتوتایپ.",
            exampleIdeaEn = "Design system and onboarding flow for a bilingual fintech savings app",
            exampleIdeaFa = "دیزاین سیستم و جریان آنبوردینگ برای اپلیکیشن پس‌انداز فین‌تک دوزبانه",
            recommendedTools = listOf("gemini", "claude", "chatgpt", "cursor"),
            subcategories = listOf(
                SubcategoryConfig("ui_design_system", "Design Systems & Tokens", "دیزاین سیستم و توکن‌ها"),
                SubcategoryConfig("ui_landing", "Landing Pages & Marketing Sites", "لندینگ‌پیج و وب‌سایت معرفی"),
                SubcategoryConfig("ui_saas", "Dashboards & SaaS Workspaces", "داشبورد و پنل‌های SaaS"),
                SubcategoryConfig("ui_mobile", "Mobile App UX & Flows", "تجربه کاربری اپلیکیشن موبایل"),
                SubcategoryConfig("ui_audit", "UX Audit & Accessibility Review", "بازبینی UX و دسترس‌پذیری")
            )
        ),
        DomainConfig(
            id = "software",
            nameEn = "Software Engineering & Coding",
            nameFa = "مهندسی نرم‌افزار و برنامه‌نویسی",
            descriptionEn = "System architecture, APIs, refactoring, debugging, tests & code reviews.",
            descriptionFa = "معماری سیستم، طراحی API، ریفکتور، دیباگ، تست و کدریویو.",
            exampleIdeaEn = "Design a resilient offline-first sync engine with conflict resolution in Kotlin",
            exampleIdeaFa = "طراحی موتور همگام‌سازی آفلاین‌محور با مدیریت تداخل در کاتلین",
            recommendedTools = listOf("cursor", "claude", "gemini", "chatgpt"),
            subcategories = listOf(
                SubcategoryConfig("dev_arch", "System Architecture & Specs", "معماری سیستم و مشخصات فنی"),
                SubcategoryConfig("dev_backend", "APIs, Databases & Backend", "API، دیتابیس و بک‌اند"),
                SubcategoryConfig("dev_frontend", "Frontend & Mobile Engineering", "فرانت‌اند و توسعه موبایل"),
                SubcategoryConfig("dev_debug", "Debugging & Code Review", "دیباگ و بازبینی کد"),
                SubcategoryConfig("dev_test", "Automated Testing & Security", "تست خودکار و امنیت")
            )
        ),
        DomainConfig(
            id = "video_motion",
            nameEn = "Video, Ads & Motion Design",
            nameFa = "ویدیو، تیزر تبلیغاتی و موشن‌گرافیک",
            descriptionEn = "Commercial video prompts, camera choreography, animation & motion direction.",
            descriptionFa = "پرامپت تیزر تبلیغاتی، حرکت دوربین، انیمیشن و کارگردانی موشن.",
            exampleIdeaEn = "15-second kinetic typography product reveal video with macro lens transitions",
            exampleIdeaFa = "تیزر ۱۵ ثانیه‌ای معرفی محصول با تایپوگرافی متحرک و ترانزیشن لنز ماکرو",
            recommendedTools = listOf("sora", "runway", "gemini"),
            subcategories = listOf(
                SubcategoryConfig("vid_ad", "Advertising & Launch Spots", "تیزر تبلیغاتی و معرفی"),
                SubcategoryConfig("vid_cinematic", "Cinematic Shot Direction", "کارگردانی نماهای سینمایی"),
                SubcategoryConfig("vid_motion", "Motion Design & Kinetic Type", "موشن‌دیزاین و تایپوگرافی متحرک"),
                SubcategoryConfig("vid_anim", "2D / 3D Animation Sequences", "سکانس انیمیشن دو و سه‌بعدی")
            )
        ),
        DomainConfig(
            id = "writing_media",
            nameEn = "Scriptwriting, Story & Podcast",
            nameFa = "فیلمنامه، داستان‌نویسی و پادکست",
            descriptionEn = "Narratives, YouTube/video scripts, podcast outlines & long-form editorial copy.",
            descriptionFa = "داستان‌پردازی، اسکریپت ویدیو، ساختار پادکست و محتوای متنی بلند.",
            exampleIdeaEn = "Outline a 12-minute narrative podcast episode about urban design in arid climates",
            exampleIdeaFa = "ساختار یک اپیزود پادکست ۱۲ دقیقه‌ای درباره طراحی شهری در اقلیم خشک",
            recommendedTools = listOf("claude", "gemini", "chatgpt"),
            subcategories = listOf(
                SubcategoryConfig("wrt_script", "Video & Commercial Scripts", "اسکریپت ویدیو و تیزر"),
                SubcategoryConfig("wrt_story", "Storytelling & Screenplays", "داستان‌نویسی و فیلمنامه"),
                SubcategoryConfig("wrt_podcast", "Podcast Outlines & Interviews", "ساختار پادکست و مصاحبه"),
                SubcategoryConfig("wrt_longform", "Long-Form Articles & Copy", "مقالات تخصصی و کپی‌رایتینگ")
            )
        ),
        DomainConfig(
            id = "branding_graphic",
            nameEn = "Graphic Design & Branding",
            nameFa = "طراحی گرافیک، برندینگ و کاتالوگ",
            descriptionEn = "Logo systems, visual identity, product catalogs, packaging & print collateral.",
            descriptionFa = "سیستم لوگو، هویت بصری، کاتالوگ محصول، بسته‌بندی و اقلام چاپی.",
            exampleIdeaEn = "Minimal geometric brand identity brief for a specialty saffron exporter",
            exampleIdeaFa = "بریف هویت بصری مینیمال و هندسی برای برند صادراتی زعفران تخصصی",
            recommendedTools = listOf("midjourney", "flux", "claude", "gemini"),
            subcategories = listOf(
                SubcategoryConfig("brd_identity", "Visual Identity & Guidelines", "هویت بصری و گایدلاین"),
                SubcategoryConfig("brd_logo", "Logo Concepts & Wordmarks", "ایده‌پردازی لوگو و تایپوگرافی"),
                SubcategoryConfig("brd_catalog", "Catalogs, Decks & Lookbooks", "کاتالوگ، پیچ‌دک و لوک‌بوک"),
                SubcategoryConfig("brd_pack", "Packaging & Marketing Assets", "بسته‌بندی و اقلام بازاریابی")
            )
        ),
        DomainConfig(
            id = "social_media",
            nameEn = "Social Media Strategy & Content",
            nameFa = "استراتژی شبکه‌های اجتماعی و محتوا",
            descriptionEn = "Content calendars, carousels, hooks, campaign playbooks & community tone.",
            descriptionFa = "تقویم محتوا، کاروسل، هوک‌ها، کمپین و لحن تعامل با مخاطب.",
            exampleIdeaEn = "30-day LinkedIn & Instagram launch plan for an architecture visualization studio",
            exampleIdeaFa = "برنامه ۳۰ روزه لینکدین و اینستاگرام برای معرفی استودیو تصویرسازی معماری",
            recommendedTools = listOf("gemini", "chatgpt", "claude"),
            subcategories = listOf(
                SubcategoryConfig("soc_strategy", "Channel Strategy & Calendars", "استراتژی کانال و تقویم محتوا"),
                SubcategoryConfig("soc_carousel", "Carousels & Short-Form Hooks", "کاروسل و قلاب‌های کوتاه"),
                SubcategoryConfig("soc_campaign", "Campaign Launches & Ads Copy", "کمپین لانچ و متن تبلیغات"),
                SubcategoryConfig("soc_brandvoice", "Tone of Voice & Repurposing", "لحن برند و بازآفرینی محتوا")
            )
        ),
        DomainConfig(
            id = "ai_agents",
            nameEn = "AI Agents & Automation",
            nameFa = "ایجنت‌های هوش مصنوعی و اتوماسیون",
            descriptionEn = "System prompts for autonomous agents, intelligent employees & n8n workflows.",
            descriptionFa = "پرامپت سیستمی ایجنت‌های خودکار، کارمندان هوشمند و گردش‌کار n8n.",
            exampleIdeaEn = "Customer triage AI agent with escalation rules, tool schemas, and guardrails",
            exampleIdeaFa = "ایجنت هوشمند تریاژ مشتریان با قوانین ارجاع، اسکیما ابزارها و گاردریل‌ها",
            recommendedTools = listOf("gemini", "claude", "chatgpt", "n8n", "custom_agent"),
            subcategories = listOf(
                SubcategoryConfig("agt_system", "Agent System Prompts & Guardrails", "پرامپت سیستمی و گاردریل"),
                SubcategoryConfig("agt_employee", "Role-Based Digital Employees", "کارمند دیجیتال مبتنی بر نقش"),
                SubcategoryConfig("agt_workflow", "n8n / Automation Pipelines", "خطوط اتوماسیون و n8n"),
                SubcategoryConfig("agt_eval", "Evaluation Rubrics & Tool Specs", "ارزیابی ایجنت و مشخصات ابزار")
            )
        ),
        DomainConfig(
            id = "research_education",
            nameEn = "Research, Education & Analysis",
            nameFa = "پژوهش، آموزش و تحلیل",
            descriptionEn = "Literature synthesis, structured summaries, lesson plans & decision frameworks.",
            descriptionFa = "ترکیب پژوهش، خلاصه‌سازی ساختاریافته، طرح درس و چارچوب تصمیم‌گیری.",
            exampleIdeaEn = "Compare three renewable cooling strategies for residential towers with citations rubric",
            exampleIdeaFa = "مقایسه سه راهکار سرمایش تجدیدپذیر برای برج‌های مسکونی با چارچوب استناد",
            recommendedTools = listOf("gemini", "claude", "chatgpt"),
            subcategories = listOf(
                SubcategoryConfig("res_synthesis", "Research Synthesis & Fact Matrix", "جمع‌بندی پژوهش و ماتریس داده"),
                SubcategoryConfig("res_summary", "Executive Summaries & Briefs", "خلاصه مدیریتی و بریف"),
                SubcategoryConfig("res_edu", "Curriculum & Interactive Tutoring", "طراحی آموزش و تدریس تعاملی"),
                SubcategoryConfig("res_analysis", "Strategic & Market Analysis", "تحلیل راهبردی و بازار")
            )
        )
    )

    val destinationTools: List<DestinationToolConfig> = listOf(
        DestinationToolConfig("gemini", "Google Gemini", "Multimodal LLM", "مدل چندوجهی", "Prefer clear Markdown sections, explicit output schema, grounded constraints, and step-by-step evaluation criteria."),
        DestinationToolConfig("chatgpt", "ChatGPT / GPT", "General LLM", "مدل عمومی", "Structure with Role, Task, Constraints, Output Format, and concise edge-case handling."),
        DestinationToolConfig("claude", "Claude", "Reasoning & Writing", "استدلال و نگارش", "Use XML-style clear delimiters (<context>, <task>, <constraints>) when helpful, precise tone, and explicit quality criteria."),
        DestinationToolConfig("midjourney", "Midjourney", "Image Generation", "تولید تصویر", "Compact visual descriptors, subject/environment/lighting/lens/composition hierarchy, comma-separated tokens, and clean --ar / --no parameter suggestions."),
        DestinationToolConfig("flux", "Flux", "Image Generation", "تولید تصویر", "Natural-language photographic description covering subject geometry, tactile materials, camera optics, lighting temperature, and composition."),
        DestinationToolConfig("sora", "Sora / Veo", "Video Generation", "تولید ویدیو", "Shot-by-shot visual timeline, subject motion, camera movement, lens focal length, lighting continuity, and pacing notes."),
        DestinationToolConfig("runway", "Runway", "Video & Motion", "ویدیو و موشن", "Concise cinematic camera directive + motion amplitude + atmosphere + visual anchor."),
        DestinationToolConfig("cursor", "Cursor / Code Agent", "Coding IDE", "محیط کدنویسی", "Strict architectural boundaries, file/interface contracts, edge cases, verification steps, and minimal diff constraints."),
        DestinationToolConfig("n8n", "n8n / Automation", "Workflow Engine", "موتور اتوماسیون", "Node-by-node trigger/transform/branch/output specification, error handling, retry rules, and JSON payload contracts."),
        DestinationToolConfig("custom_agent", "Custom AI Agent", "System Prompt", "پرامپت سیستمی", "Mission, decision boundaries, tool-call policy, escalation rules, prompt-injection defense, and strict output format.")
    )

    val aiAgents: List<AiAgentConfig> = listOf(
        AiAgentConfig(
            id = "orchestrator",
            nameEn = "AI Orchestrator",
            nameFa = "هماهنگ‌کننده هوشمند",
            roleEn = "Classifies the user's request, selects only required logical stages, and manages workflow routing.",
            roleFa = "درخواست کاربر را تحلیل کرده و تنها مراحل منطقی موردنیاز را فعال و هدایت می‌کند.",
            executionModelEn = "Logical stage executed inside Gemini Call 1 (Analysis)",
            executionModelFa = "مرحله منطقی در فراخوانی اول Gemini (تحلیل)",
            activatedWhenEn = "Every generation",
            activatedWhenFa = "در تمام تولیدها",
            alwaysActive = true
        ),
        AiAgentConfig(
            id = "interview_agent",
            nameEn = "Interview Agent",
            nameFa = "متخصص مصاحبه هوشمند",
            roleEn = "Detects missing critical parameters and generates 2–5 concise, high-impact clarifying questions.",
            roleFa = "اطلاعات حیاتی گم‌شده را شناسایی و ۲ تا ۵ سؤال کوتاه و کاربردی می‌پرسد.",
            executionModelEn = "Gemini Call 1 (Structured JSON Interview)",
            executionModelFa = "فراخوانی اول Gemini (مصاحبه ساختاری)",
            activatedWhenEn = "Guided Mode or missing details",
            activatedWhenFa = "حالت هدایت‌شده یا کمبود جزئیات",
            alwaysActive = false
        ),
        AiAgentConfig(
            id = "context_agent",
            nameEn = "Context Agent",
            nameFa = "مدیریت زمینه با رضایت",
            roleEn = "Surfaces relevant items from the chosen Context Profile and strictly excludes any item without explicit user approval.",
            roleFa = "موارد مرتبط از پروفایل زمینه را نمایش می‌دهد و بدون تأیید صریح کاربر چیزی تزریق نمی‌کند.",
            executionModelEn = "Deterministic client-side consent gate",
            executionModelFa = "دروازه قطعی تأیید رضایت در کلاینت",
            activatedWhenEn = "When a Context Profile is selected",
            activatedWhenFa = "هنگام انتخاب پروفایل زمینه",
            alwaysActive = false
        ),
        AiAgentConfig(
            id = "domain_expert",
            nameEn = "Domain Expert",
            nameFa = "متخصص حوزه تخصصی",
            roleEn = "Applies terminology, standards, and structural patterns specific to the selected domain and subcategory.",
            roleFa = "اصطلاحات، استانداردها و الگوهای تخصصی حوزه انتخاب‌شده را اعمال می‌کند.",
            executionModelEn = "Logical persona inside Gemini Call 2 (Synthesis)",
            executionModelFa = "نقش منطقی در فراخوانی دوم Gemini (سنتز)",
            activatedWhenEn = "Every generation",
            activatedWhenFa = "در تمام تولیدها",
            alwaysActive = true
        ),
        AiAgentConfig(
            id = "tool_specialist",
            nameEn = "Tool Specialist",
            nameFa = "متخصص ابزار مقصد",
            roleEn = "Adapts structure, tokens, parameters, and formatting syntax for Gemini, Claude, ChatGPT, Midjourney, Flux, Sora, Cursor, or n8n.",
            roleFa = "ساختار و پارامترها را دقیقاً برای ابزار مقصد بهینه‌سازی می‌کند.",
            executionModelEn = "Logical rule-set inside Gemini Call 2 (Synthesis)",
            executionModelFa = "قوانین منطقی در فراخوانی دوم Gemini (سنتز)",
            activatedWhenEn = "Every generation",
            activatedWhenFa = "در تمام تولیدها",
            alwaysActive = true
        ),
        AiAgentConfig(
            id = "prompt_engineer",
            nameEn = "Prompt Engineer",
            nameFa = "مهندس پرامپت",
            roleEn = "Compiles Role, Objective, Context, Instructions, Constraints, Specs, Format, Quality Bar, and Negative Constraints.",
            roleFa = "پرامپت نهایی را با بخش‌های استاندارد و بدون جملات اضافه تدوین می‌کند.",
            executionModelEn = "Gemini Call 2 (Streaming Structured Synthesis)",
            executionModelFa = "فراخوانی دوم Gemini (تولید ساختاری جریانی)",
            activatedWhenEn = "Every generation",
            activatedWhenFa = "در تمام تولیدها",
            alwaysActive = true
        ),
        AiAgentConfig(
            id = "quality_reviewer",
            nameEn = "Quality Reviewer",
            nameFa = "بازبین کیفیت پرامپت",
            roleEn = "Produces a transparent heuristic score (0–100) across 8 dimensions, flags assumptions/warnings, and lists actionable fixes.",
            roleFa = "امتیاز تحلیلی ۰ تا ۱۰۰ در ۸ بُعد، هشدارها، فرضیات و پیشنهادهای بهبود ارائه می‌دهد.",
            executionModelEn = "Gemini Call 2 (Structured Review Schema)",
            executionModelFa = "فراخوانی دوم Gemini (ارزیابی ساختاری)",
            activatedWhenEn = "Every generation",
            activatedWhenFa = "در تمام تولیدها",
            alwaysActive = true
        )
    )

    val starterTemplates: List<StarterTemplate> = listOf(
        StarterTemplate(
            id = "tpl_arch_vis",
            titleEn = "Architectural Daylight Visualization",
            titleFa = "رندر معماری با نور طبیعی",
            descriptionEn = "Exterior or courtyard architectural render with materials, camera optics, and atmosphere.",
            descriptionFa = "رندر نما یا حیاط با مشخصات متریال، لنز دوربین و اتمسفر.",
            domainId = "architecture",
            subcategoryId = "arch_vis",
            destinationToolId = "midjourney",
            detailLevel = DetailLevel.EXPERT,
            outputLanguage = OutputLanguage.BILINGUAL,
            templateTextEn = "Modern [building type] featuring [primary materials], [lighting condition], [landscape context], shot on 24mm tilt-shift lens, realistic glass reflections, zero clutter.",
            templateTextFa = "ساختمان مدرن [نوع بنا] با ترکیب [متریال‌های اصلی]، [شرایط نورپردازی]، [زمینه محوطه]، عکاسی‌شده با لنز تیلت‌شیفت ۲۴ میلی‌متری و بازتاب طبیعی شیشه.",
            tags = listOf("architecture", "render", "exterior")
        ),
        StarterTemplate(
            id = "tpl_arch_board",
            titleEn = "Architecture Presentation Board Brief",
            titleFa = "بریف شیت پرزانته معماری",
            descriptionEn = "Structured layout plan for competition boards, diagrams, and hierarchy.",
            descriptionFa = "ساختار صفحه‌آرایی شیت مسابقه، دیاگرام‌ها و سلسله‌مراتب بصری.",
            domainId = "architecture",
            subcategoryId = "arch_board",
            destinationToolId = "claude",
            detailLevel = DetailLevel.PROFESSIONAL,
            outputLanguage = OutputLanguage.BILINGUAL,
            templateTextEn = "Organize an A1 architectural competition board for [project name] highlighting site analysis, massing sequence, floor plans, section, and hero perspective.",
            templateTextFa = "ساختار یک شیت مسابقه A1 برای پروژه [نام پروژه] شامل تحلیل سایت، دیاگرام حجمی، پلان‌ها، مقطع و پرسپکتیو اصلی.",
            tags = listOf("board", "competition", "diagram")
        ),
        StarterTemplate(
            id = "tpl_product_photo",
            titleEn = "Editorial Product Photography",
            titleFa = "عکاسی تبلیغاتی ادیتوریال محصول",
            descriptionEn = "Luxury studio still-life framing with material highlights and lighting direction.",
            descriptionFa = "کادربندی استودیویی لوکس با تأکید بر بافت و نورپردازی.",
            domainId = "image_art",
            subcategoryId = "img_photo",
            destinationToolId = "flux",
            detailLevel = DetailLevel.PROFESSIONAL,
            outputLanguage = OutputLanguage.EN,
            templateTextEn = "Studio commercial shot of [product] placed on [surface texture], soft side key light, delicate caustic shadows, shallow depth of field, clean negative space for headline.",
            templateTextFa = "عکس تبلیغاتی استودیویی از [محصول] روی [بافت سطح] با نور جانبی نرم، سایه‌های ظریف و فضای منفی تمیز برای تیتر.",
            tags = listOf("product", "studio", "photography")
        ),
        StarterTemplate(
            id = "tpl_ui_system",
            titleEn = "Design System & Token Spec",
            titleFa = "مشخصات دیزاین سیستم و توکن‌ها",
            descriptionEn = "Complete color, typography, spacing, and accessible component specification.",
            descriptionFa = "پالت رنگ، تایپوگرافی، فاصله‌گذاری و قواعد دسترس‌پذیری کامپوننت‌ها.",
            domainId = "web_ui_ux",
            subcategoryId = "ui_design_system",
            destinationToolId = "gemini",
            detailLevel = DetailLevel.EXPERT,
            outputLanguage = OutputLanguage.BILINGUAL,
            templateTextEn = "Create a WCAG AA compliant design system for [product type] supporting light/dark themes, RTL/LTR mirroring, 8px grid, and component states.",
            templateTextFa = "طراحی دیزاین سیستم مطابق WCAG AA برای [نوع محصول] با پشتیبانی از تم روشن/تاریک، RTL/LTR و شبکه ۸ پیکسلی.",
            tags = listOf("ui", "tokens", "accessibility")
        ),
        StarterTemplate(
            id = "tpl_code_arch",
            titleEn = "Backend / Mobile Architecture Spec",
            titleFa = "سند معماری نرم‌افزار",
            descriptionEn = "Boundaries, data models, failure recovery, concurrency, and test strategy.",
            descriptionFa = "مرزبندی ماژول‌ها، مدل داده، مدیریت خطا و استراتژی تست.",
            domainId = "software",
            subcategoryId = "dev_arch",
            destinationToolId = "cursor",
            detailLevel = DetailLevel.EXPERT,
            outputLanguage = OutputLanguage.EN,
            templateTextEn = "Architect [feature or service] using [stack]. Define module contracts, schema invariants, retry/backoff behavior, security boundaries, and unit test plan.",
            templateTextFa = "طراحی معماری [قابلیت یا سرویس] با [تکنولوژی] شامل قرارداد ماژول‌ها، قواعد امنیت، مدیریت خطا و برنامه تست.",
            tags = listOf("architecture", "api", "testing")
        ),
        StarterTemplate(
            id = "tpl_video_ad",
            titleEn = "15s Product Launch Video Ad",
            titleFa = "تیزر تبلیغاتی ۱۵ ثانیه‌ای معرفی محصول",
            descriptionEn = "Three-beat visual shot list with camera movement and pacing notes.",
            descriptionFa = "دکوپاژ سه‌بخشی با حرکت دوربین و ریتم تدوین.",
            domainId = "video_motion",
            subcategoryId = "vid_ad",
            destinationToolId = "sora",
            detailLevel = DetailLevel.PROFESSIONAL,
            outputLanguage = OutputLanguage.BILINGUAL,
            templateTextEn = "Direct a 15-second launch video for [product] in 3 scenes: hook macro reveal, hero interaction, minimal logo end-card with ambient rim lighting.",
            templateTextFa = "کارگردانی تیزر ۱۵ ثانیه‌ای برای [محصول] در سه پلان: قلاب ماکرو، تعامل اصلی و اندکارد مینیمال لوگو.",
            tags = listOf("video", "ad", "launch")
        ),
        StarterTemplate(
            id = "tpl_podcast_script",
            titleEn = "Narrative Podcast Outline",
            titleFa = "ساختار پادکست روایی",
            descriptionEn = "Cold open hook, story arcs, listener takeaways, and sound cue guidance.",
            descriptionFa = "قلاب آغازین، قوس داستانی، جمع‌بندی و نشانه‌های صوتی.",
            domainId = "writing_media",
            subcategoryId = "wrt_podcast",
            destinationToolId = "claude",
            detailLevel = DetailLevel.ADVANCED,
            outputLanguage = OutputLanguage.BILINGUAL,
            templateTextEn = "Write an outline for a [duration]-minute podcast episode on [topic] aimed at [audience], including cold open, 3 story segments, reflection prompts, and outro.",
            templateTextFa = "طراحی ساختار یک اپیزود پادکست [مدت] دقیقه‌ای درباره [موضوع] برای [مخاطب] شامل مقدمه جذاب، سه بخش اصلی و جمع‌بندی.",
            tags = listOf("podcast", "script", "story")
        ),
        StarterTemplate(
            id = "tpl_brand_guide",
            titleEn = "Visual Identity Brief",
            titleFa = "بریف هویت بصری برند",
            descriptionEn = "Brand positioning, typographic direction, palette rules, and usage restrictions.",
            descriptionFa = "جایگاه برند، جهت تایپوگرافی، پالت رنگ و محدودیت‌های استفاده.",
            domainId = "branding_graphic",
            subcategoryId = "brd_identity",
            destinationToolId = "gemini",
            detailLevel = DetailLevel.PROFESSIONAL,
            outputLanguage = OutputLanguage.BILINGUAL,
            templateTextEn = "Develop a visual identity brief for [brand name] in [industry], defining positioning, geometric mark principles, typography pairing, palette tokens, and do/don't rules.",
            templateTextFa = "تدوین بریف هویت بصری برای برند [نام برند] در صنعت [حوزه] شامل جایگاه‌سازی، اصول نشانه، تایپوگرافی، پالت رنگ و بایدها/نبایدها.",
            tags = listOf("branding", "logo", "identity")
        ),
        StarterTemplate(
            id = "tpl_social_plan",
            titleEn = "30-Day Content Launch Calendar",
            titleFa = "تقویم محتوای ۳۰ روزه لانچ",
            descriptionEn = "Pillars, hook angles, format mix, CTA matrix, and repurposing workflow.",
            descriptionFa = "ستون‌های محتوا، هوک‌ها، ترکیب فرمت و مسیر بازآفرینی.",
            domainId = "social_media",
            subcategoryId = "soc_strategy",
            destinationToolId = "chatgpt",
            detailLevel = DetailLevel.PROFESSIONAL,
            outputLanguage = OutputLanguage.BILINGUAL,
            templateTextEn = "Build a 30-day content launch plan across [channels] for [offer] with 4 content pillars, scroll-stopping hooks, carousel outlines, and weekly conversion checkpoints.",
            templateTextFa = "طراحی تقویم ۳۰ روزه محتوا در [کانال‌ها] برای [پیشنهاد] با ۴ ستون محتوا، قلاب‌های جذاب و سناریوی کاروسل.",
            tags = listOf("social", "calendar", "growth")
        ),
        StarterTemplate(
            id = "tpl_ai_agent",
            titleEn = "Autonomous Support Agent Prompt",
            titleFa = "پرامپت سیستمی ایجنت پشتیبانی",
            descriptionEn = "Role boundaries, tool-calling policy, prompt-injection defense, and escalation.",
            descriptionFa = "مرزهای نقش، قواعد فراخوانی ابزار، دفاع در برابر تزریق پرامپت و ارجاع.",
            domainId = "ai_agents",
            subcategoryId = "agt_system",
            destinationToolId = "custom_agent",
            detailLevel = DetailLevel.EXPERT,
            outputLanguage = OutputLanguage.EN,
            templateTextEn = "Write a production system prompt for a [domain] AI agent with tool schemas [tools], strict refusal/escalation policies, untrusted-input isolation, and JSON output validation.",
            templateTextFa = "نوشتن پرامپت سیستمی برای ایجنت [حوزه] با ابزارهای [ابزارها]، سیاست ارجاع انسانی و جداسازی ورودی نامعتبر.",
            tags = listOf("agent", "guardrails", "automation")
        ),
        StarterTemplate(
            id = "tpl_n8n_flow",
            titleEn = "n8n Automation Spec",
            titleFa = "مشخصات گردش‌کار n8n",
            descriptionEn = "Trigger, transforms, LLM node contract, retries, and alerting.",
            descriptionFa = "تریگر، تبدیل داده، قرارداد نود AI، تلاش مجدد و هشدار خطا.",
            domainId = "ai_agents",
            subcategoryId = "agt_workflow",
            destinationToolId = "n8n",
            detailLevel = DetailLevel.PROFESSIONAL,
            outputLanguage = OutputLanguage.EN,
            templateTextEn = "Design an n8n workflow triggered by [event] that validates inputs, calls [model/API], handles rate-limit retries with exponential backoff, and logs status without PII.",
            templateTextFa = "طراحی گردش‌کار n8n با تریگر [رویداد] شامل اعتبارسنجی، فراخوانی مدل، مدیریت تلاش مجدد و لاگ بدون اطلاعات حساس.",
            tags = listOf("n8n", "automation", "workflow")
        ),
        StarterTemplate(
            id = "tpl_research_matrix",
            titleEn = "Structured Research Comparison",
            titleFa = "ماتریس مقایسه پژوهش",
            descriptionEn = "Criteria-based synthesis separating verified evidence from assumptions.",
            descriptionFa = "جمع‌بندی معیارمحور با تفکیک شواهد تأییدشده از فرضیات.",
            domainId = "research_education",
            subcategoryId = "res_synthesis",
            destinationToolId = "gemini",
            detailLevel = DetailLevel.PROFESSIONAL,
            outputLanguage = OutputLanguage.BILINGUAL,
            templateTextEn = "Compare [options A, B, C] across [criteria] for [decision context]. Separate confirmed facts from assumptions, highlight trade-offs, and conclude with a decision checklist.",
            templateTextFa = "مقایسه [گزینه‌ها] بر اساس [معیارها] برای [زمینه تصمیم] با تفکیک واقعیات تأییدشده از فرضیات و چک‌لیست تصمیم.",
            tags = listOf("research", "summary", "analysis"),
            category = TemplateCategory.AI_RESEARCH
        ),
        // --- Coding Templates ---
        StarterTemplate(
            id = "tpl_code_review",
            titleEn = "Code Review & Bug Diagnosis",
            titleFa = "بازبینی کد و ریشه‌یابی باگ",
            descriptionEn = "Find bugs, race conditions, security flaws, and minimal targeted fixes.",
            descriptionFa = "شناسایی باگ‌ها، شرایط رقابتی، حفره‌های امنیتی و ارائه اصلاحات حداقلی.",
            domainId = "software",
            subcategoryId = "dev_debug",
            destinationToolId = "cursor",
            detailLevel = DetailLevel.EXPERT,
            outputLanguage = OutputLanguage.EN,
            templateTextEn = "Review this [language or framework] code for [feature or module]. Identify correctness bugs, edge cases, security risks, and performance bottlenecks. Return prioritized findings with line references and minimal patch suggestions.",
            templateTextFa = "این کد [زبان یا فریم‌ورک] برای [قابلیت یا ماژول] را بازبینی کن. باگ‌های منطقی، موارد مرزی، ریسک‌های امنیتی و گلوگاه‌های عملکردی را اولویت‌بندی کرده و اصلاحات حداقلی پیشنهاد بده.",
            tags = listOf("coding", "review", "debugging", "security"),
            category = TemplateCategory.CODING
        ),
        StarterTemplate(
            id = "tpl_code_refactor",
            titleEn = "Refactor & Performance Audit",
            titleFa = "ریفکتور و بهینه‌سازی عملکرد",
            descriptionEn = "Improve readability, modularity, and runtime efficiency without breaking behavior.",
            descriptionFa = "بهبود خوانایی، ماژولار بودن و سرعت اجرا بدون تغییر رفتار بیرونی.",
            domainId = "software",
            subcategoryId = "dev_arch",
            destinationToolId = "claude",
            detailLevel = DetailLevel.EXPERT,
            outputLanguage = OutputLanguage.EN,
            templateTextEn = "Refactor [file or class] in [language] to reduce complexity and improve [performance goal]. Preserve all public API contracts, list before/after trade-offs, and keep changes small and reversible.",
            templateTextFa = "کد [فایل یا کلاس] را در [زبان] برای کاهش پیچیدگی و بهبود [هدف عملکردی] ریفکتور کن. قراردادهای عمومی را حفظ کن و مزایا و معایب قبل و بعد را توضیح بده.",
            tags = listOf("coding", "refactor", "performance", "clean-code"),
            category = TemplateCategory.CODING
        ),
        StarterTemplate(
            id = "tpl_api_design",
            titleEn = "REST / GraphQL API Contract",
            titleFa = "طراحی قرارداد API (REST / GraphQL)",
            descriptionEn = "Endpoints, schemas, authentication rules, pagination, and error envelopes.",
            descriptionFa = "طراحی اندپوینت‌ها، اسکیما، احراز هویت، صفحه‌بندی و ساختار خطاها.",
            domainId = "software",
            subcategoryId = "dev_backend",
            destinationToolId = "gemini",
            detailLevel = DetailLevel.PROFESSIONAL,
            outputLanguage = OutputLanguage.EN,
            templateTextEn = "Design a [REST or GraphQL] API for [product domain] supporting [core actions]. Specify request/response schemas, auth scopes, idempotency rules, pagination, rate limits, and consistent error codes.",
            templateTextFa = "یک API به سبک [REST یا GraphQL] برای [حوزه محصول] و عملیات‌های [عملیات اصلی] طراحی کن شامل اسکیمای درخواست/پاسخ، سطح دسترسی، صفحه‌بندی و کدهای خطا.",
            tags = listOf("coding", "api", "backend", "schema"),
            category = TemplateCategory.CODING
        ),
        StarterTemplate(
            id = "tpl_unit_tests",
            titleEn = "Automated Unit Test Generator",
            titleFa = "تولید تست‌های واحد خودکار",
            descriptionEn = "Comprehensive test matrix covering happy paths, boundaries, and failure states.",
            descriptionFa = "ماتریس تست کامل شامل سناریوهای موفق، مرزی و مدیریت خطا.",
            domainId = "software",
            subcategoryId = "dev_test",
            destinationToolId = "cursor",
            detailLevel = DetailLevel.PROFESSIONAL,
            outputLanguage = OutputLanguage.EN,
            templateTextEn = "Write unit tests for [component or function] using [test framework]. Cover happy paths, null/empty inputs, boundary values, async/error states, and mock only external boundaries.",
            templateTextFa = "برای [کامپوننت یا تابع] با استفاده از [فریم‌ورک تست] تست واحد بنویس شامل مسیر عادی، ورودی‌های خالی، مقادیر مرزی و خطاها بدون تست‌کردن پیاده‌سازی داخلی.",
            tags = listOf("coding", "testing", "qa", "junit"),
            category = TemplateCategory.CODING
        ),
        // --- Marketing Templates ---
        StarterTemplate(
            id = "tpl_landing_copy",
            titleEn = "High-Converting Landing Page Copy",
            titleFa = "متن لندینگ‌پیج پربازده",
            descriptionEn = "Hero headline, value proposition, social proof, FAQ, and sharp CTA sections.",
            descriptionFa = "تیتر اصلی، ارزش پیشنهادی، اثبات اجتماعی، سوالات متداول و فراخوان اقدام.",
            domainId = "social_media",
            subcategoryId = "soc_campaign",
            destinationToolId = "claude",
            detailLevel = DetailLevel.PROFESSIONAL,
            outputLanguage = OutputLanguage.BILINGUAL,
            templateTextEn = "Write landing page copy for [product or offer] targeting [target audience] whose main pain point is [pain point]. Include 3 hero headline options, subheadline, benefit bullets, objection-handling FAQ, and primary CTA in a [tone] voice.",
            templateTextFa = "متن یک لندینگ‌پیج برای [محصول یا پیشنهاد] با مخاطب [مخاطب هدف] و دغدغه اصلی [درد اصلی] بنویس شامل ۳ پیشنهاد تیتر، مزایا، سوالات متداول و دکمه اقدام با لحن [لحن].",
            tags = listOf("marketing", "copywriting", "landing-page", "conversion"),
            category = TemplateCategory.MARKETING
        ),
        StarterTemplate(
            id = "tpl_email_sequence",
            titleEn = "Email Launch & Nurture Sequence",
            titleFa = "دنباله ایمیل لانچ و پرورش سرنخ",
            descriptionEn = "5-email sequence with subject line tests, story hooks, and clear CTAs.",
            descriptionFa = "۵ ایمیل پیاپی با تست موضوع، قلاب داستانی و فراخوان اقدام شفاف.",
            domainId = "social_media",
            subcategoryId = "soc_campaign",
            destinationToolId = "gemini",
            detailLevel = DetailLevel.PROFESSIONAL,
            outputLanguage = OutputLanguage.BILINGUAL,
            templateTextEn = "Create a 5-email launch sequence for [product or service] sent to [audience segment]. For each email include goal, 2 subject line A/B variants, preview text, body under 180 words, and one clear CTA.",
            templateTextFa = "یک دنباله ۵ ایمیلی برای معرفی [محصول یا خدمت] به [دسته مخاطب] طراحی کن شامل هدف هر ایمیل، ۲ عنوان برای تست A/B، پیش‌نمایش و متن کوتاه زیر ۱۸۰ کلمه.",
            tags = listOf("marketing", "email", "funnel", "launch"),
            category = TemplateCategory.MARKETING
        ),
        StarterTemplate(
            id = "tpl_ad_hooks",
            titleEn = "Paid Ad Hooks & A/B Variants",
            titleFa = "قلاب تبلیغات کلیکی و تست A/B",
            descriptionEn = "Scroll-stopping ad angles across problem, proof, curiosity, and comparison.",
            descriptionFa = "زاویه‌های تبلیغاتی متنوع شامل مشکل، اثبات، کنجکاوی و مقایسه.",
            domainId = "social_media",
            subcategoryId = "soc_carousel",
            destinationToolId = "chatgpt",
            detailLevel = DetailLevel.ADVANCED,
            outputLanguage = OutputLanguage.BILINGUAL,
            templateTextEn = "Generate 12 ad copy variations for [platform] promoting [product] to [audience] with budget goal [goal]. Group variants by hook angle (pain, curiosity, social proof, comparison) with headline, body, and CTA.",
            templateTextFa = "۱۲ نسخه متن تبلیغاتی برای [پلتفرم] جهت معرفی [محصول] به [مخاطب] با هدف [هدف] تولید کن در ۴ زاویه: دغدغه، کنجکاوی، اثبات اجتماعی و مقایسه.",
            tags = listOf("marketing", "ads", "hooks", "ab-test"),
            category = TemplateCategory.MARKETING
        ),
        // --- Creative Writing Templates ---
        StarterTemplate(
            id = "tpl_story_scene",
            titleEn = "Short Story Scene Builder",
            titleFa = "طراحی صحنه داستان کوتاه",
            descriptionEn = "Sensory atmosphere, dramatic tension, subtext dialogue, and turning point.",
            descriptionFa = "فضاسازی حسی، کشمکش دراماتیک، زیرمتن دیالوگ و نقطه عطف صحنه.",
            domainId = "writing_media",
            subcategoryId = "wrt_story",
            destinationToolId = "claude",
            detailLevel = DetailLevel.PROFESSIONAL,
            outputLanguage = OutputLanguage.BILINGUAL,
            templateTextEn = "Write a vivid [genre] scene set in [location and time] featuring [characters]. Build tension around [core conflict], use grounded sensory details and subtext in dialogue, and end on a compelling emotional turn.",
            templateTextFa = "یک صحنه [ژانر] در [مکان و زمان] با حضور [شخصیت‌ها] بنویس. تنش را پیرامون [تضاد اصلی] با جزئیات حسی و دیالوگ‌های دارای زیرمتن بساز و با یک چرخش احساسی تمام کن.",
            tags = listOf("creative-writing", "story", "fiction", "scene"),
            category = TemplateCategory.CREATIVE_WRITING
        ),
        StarterTemplate(
            id = "tpl_character_sheet",
            titleEn = "Character Profile & Voice Sheet",
            titleFa = "پروفایل شخصیت و لحن دیالوگ",
            descriptionEn = "Motivation, contradiction, backstory wound, speech cadence, and sample lines.",
            descriptionFa = "انگیزه، تضاد درونی، گذشته، ریتم گفتار و نمونه دیالوگ‌ها.",
            domainId = "writing_media",
            subcategoryId = "wrt_story",
            destinationToolId = "gemini",
            detailLevel = DetailLevel.ADVANCED,
            outputLanguage = OutputLanguage.BILINGUAL,
            templateTextEn = "Develop a layered character profile for [character name or role] in a [genre] story. Include core desire, hidden fear, fatal contradiction, speech rhythm, 3 signature behaviors, and 4 sample dialogue lines.",
            templateTextFa = "یک پروفایل شخصیت چندلایه برای [نام یا نقش شخصیت] در داستان [ژانر] بساز شامل خواسته اصلی، ترس پنهان، تضاد درونی، سبک گفتار و ۴ نمونه دیالوگ.",
            tags = listOf("creative-writing", "character", "worldbuilding", "dialogue"),
            category = TemplateCategory.CREATIVE_WRITING
        ),
        StarterTemplate(
            id = "tpl_video_script",
            titleEn = "Video Hook & Scriptwriter",
            titleFa = "فیلمنامه کوتاه و قلاب ویدیو",
            descriptionEn = "Retention-focused opening hook, visual b-roll cues, pacing, and payoff.",
            descriptionFa = "قلاب آغازین نگهداشت مخاطب، نشانه‌های تصویرسازی (B-roll)، ریتم و جمع‌بندی.",
            domainId = "writing_media",
            subcategoryId = "wrt_script",
            destinationToolId = "claude",
            detailLevel = DetailLevel.PROFESSIONAL,
            outputLanguage = OutputLanguage.BILINGUAL,
            templateTextEn = "Write a [duration] script for a [platform] video about [topic] targeting [audience]. Open with a strong visual/spoken hook in the first 3 seconds, include inline B-roll visual cues, conversational pacing, and a crisp closing takeaway.",
            templateTextFa = "یک اسکریپت [مدت] برای ویدیوی [پلتفرم] درباره [موضوع] برای [مخاطب] بنویس شامل قلاب قوی ۳ ثانیه اول، راهنمای نماهای کمکی (B-roll)، ریتم محاوره‌ای و جمع‌بندی ماندگار.",
            tags = listOf("creative-writing", "script", "youtube", "video"),
            category = TemplateCategory.CREATIVE_WRITING
        ),
        StarterTemplate(
            id = "tpl_essay_outline",
            titleEn = "Long-Form Essay & Op-Ed",
            titleFa = "ساختار مقاله بلند و یادداشت تحلیلی",
            descriptionEn = "Thesis tension, narrative opening, evidence pillars, counterargument, and close.",
            descriptionFa = "تز محوری، شروع روایی، ستون‌های استدلال، پاسخ به نقد و پایان اثرگذار.",
            domainId = "writing_media",
            subcategoryId = "wrt_longform",
            destinationToolId = "chatgpt",
            detailLevel = DetailLevel.EXPERT,
            outputLanguage = OutputLanguage.BILINGUAL,
            templateTextEn = "Structure and draft a [word count]-word essay on [topic] arguing [central thesis] for [publication or audience]. Include a narrative lede, 3 evidence-backed sections, a steelmanned counterargument, and a resonant closing line.",
            templateTextFa = "ساختار و پیش‌نویس یک مقاله [تعداد کلمه] کلمه‌ای درباره [موضوع] با تز اصلی [ایده محوری] برای [مخاطب] طراحی کن شامل شروع روایی، ۳ استدلال اصلی، نقد مخالف و پایان قدرتمند.",
            tags = listOf("creative-writing", "essay", "editorial", "opinion"),
            category = TemplateCategory.CREATIVE_WRITING
        )
    )

    fun domainById(id: String): DomainConfig =
        domains.firstOrNull { it.id == id } ?: domains.first()

    fun toolById(id: String): DestinationToolConfig =
        destinationTools.firstOrNull { it.id == id } ?: destinationTools.first()

    fun agentById(id: String): AiAgentConfig =
        aiAgents.firstOrNull { it.id == id } ?: aiAgents.first()
}
