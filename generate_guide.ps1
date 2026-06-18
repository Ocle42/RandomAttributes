$basePath = "src\main\resources\data\randomattributes\modonomicon\books\guide"
New-Item -ItemType Directory -Force "$basePath\categories" | Out-Null
New-Item -ItemType Directory -Force "$basePath\entries\basics" | Out-Null
New-Item -ItemType Directory -Force "$basePath\entries\catalysts" | Out-Null
New-Item -ItemType Directory -Force "$basePath\entries\advanced" | Out-Null
New-Item -ItemType Directory -Force "$basePath\entries\experimental" | Out-Null

# Category files
Set-Content "$basePath\categories\catalysts.json" '{"name": "book.randomattributes.guide.category.catalysts.name", "icon": "minecraft:lapis_lazuli", "sort_number": 1}'
Set-Content "$basePath\categories\advanced.json" '{"name": "book.randomattributes.guide.category.advanced.name", "icon": "minecraft:zombie_head", "sort_number": 2}'
Set-Content "$basePath\categories\experimental.json" '{"name": "book.randomattributes.guide.category.experimental.name", "icon": "minecraft:dragon_egg", "sort_number": 3}'

# Entries - Basics
Set-Content "$basePath\entries\basics\leveling.json" '{
  "category": "randomattributes:basics",
  "icon": "minecraft:experience_bottle",
  "name": "book.randomattributes.guide.entry.leveling.name",
  "description": "book.randomattributes.guide.entry.leveling.desc",
  "x": 1, "y": 0, "sort_number": 1,
  "pages": [
    {"type": "modonomicon:text", "text": "book.randomattributes.guide.page.leveling.1"}
  ]
}'

# Entries - Catalysts
Set-Content "$basePath\entries\catalysts\basic.json" '{
  "category": "randomattributes:catalysts",
  "icon": "minecraft:magma_cream",
  "name": "book.randomattributes.guide.entry.basic_catalysts.name",
  "description": "book.randomattributes.guide.entry.basic_catalysts.desc",
  "x": 0, "y": 0, "sort_number": 0,
  "pages": [
    {"type": "modonomicon:text", "text": "book.randomattributes.guide.page.basic.1"},
    {"type": "modonomicon:text", "text": "book.randomattributes.guide.page.basic.2"}
  ]
}'
Set-Content "$basePath\entries\catalysts\special.json" '{
  "category": "randomattributes:catalysts",
  "icon": "minecraft:fermented_spider_eye",
  "name": "book.randomattributes.guide.entry.special_catalysts.name",
  "description": "book.randomattributes.guide.entry.special_catalysts.desc",
  "x": 1, "y": 0, "sort_number": 1,
  "pages": [
    {"type": "modonomicon:text", "text": "book.randomattributes.guide.page.special.1"},
    {"type": "modonomicon:text", "text": "book.randomattributes.guide.page.special.2"}
  ]
}'

# Entries - Advanced
Set-Content "$basePath\entries\advanced\mechanics.json" '{
  "category": "randomattributes:advanced",
  "icon": "minecraft:compass",
  "name": "book.randomattributes.guide.entry.mechanics.name",
  "description": "book.randomattributes.guide.entry.mechanics.desc",
  "x": 0, "y": 0, "sort_number": 0,
  "pages": [
    {"type": "modonomicon:text", "text": "book.randomattributes.guide.page.mechanics.1"}
  ]
}'

# Entries - Experimental
Set-Content "$basePath\entries\experimental\overview.json" '{
  "category": "randomattributes:experimental",
  "icon": "minecraft:command_block",
  "name": "book.randomattributes.guide.entry.experimental_overview.name",
  "description": "book.randomattributes.guide.entry.experimental_overview.desc",
  "x": 0, "y": 0, "sort_number": 0,
  "pages": [
    {"type": "modonomicon:text", "text": "book.randomattributes.guide.page.exp_overview.1"}
  ]
}'
Set-Content "$basePath\entries\experimental\fatigue.json" '{
  "category": "randomattributes:experimental",
  "icon": "minecraft:anvil",
  "name": "book.randomattributes.guide.entry.experimental_fatigue.name",
  "description": "book.randomattributes.guide.entry.experimental_fatigue.desc",
  "x": 1, "y": 0, "sort_number": 1,
  "pages": [
    {"type": "modonomicon:text", "text": "book.randomattributes.guide.page.exp_fatigue.1"},
    {"type": "modonomicon:text", "text": "book.randomattributes.guide.page.exp_fatigue.2"},
    {"type": "modonomicon:text", "text": "book.randomattributes.guide.page.exp_fatigue.3"}
  ]
}'

# Lang files appending
function Add-LangKeys {
    param($path, $keys)
    $content = Get-Content $path -Raw -Encoding UTF8
    $content = $content.Trim()
    if ($content.EndsWith("}")) {
        $content = $content.Substring(0, $content.Length - 1)
        $content = $content.TrimEnd()
        if (-not $content.EndsWith(",")) {
            $content += ","
        }
        $content += "`r`n" + $keys + "`r`n}"
        [IO.File]::WriteAllText($path, $content, [Text.Encoding]::UTF8)
    }
}

$enKeys = @"
    "book.randomattributes.guide.category.catalysts.name": "Catalysts",
    "book.randomattributes.guide.category.advanced.name": "Advanced Mechanics",
    "book.randomattributes.guide.category.experimental.name": "Experimental Mode",
    "book.randomattributes.guide.entry.leveling.name": "Item Leveling",
    "book.randomattributes.guide.entry.leveling.desc": "How your gear grows stronger.",
    "book.randomattributes.guide.page.leveling.1": "As you gain experience, your equipped items with attributes also gain XP. When an item levels up, its positive attributes increase by 15%!",
    "book.randomattributes.guide.entry.basic_catalysts.name": "Basic Catalysts",
    "book.randomattributes.guide.entry.basic_catalysts.desc": "Standard reforging materials.",
    "book.randomattributes.guide.page.basic.1": "Lapis Lazuli: Completely random attributes.\nMagma Cream: Melee combat (Damage, Attack Speed).\nGhast Tear: Defense (Health, Armor).\nPhantom Membrane: Agility (Speed, Stealth).",
    "book.randomattributes.guide.page.basic.2": "Emerald: Utility (Luck, Magnet).\nAmethyst Shard: Magic (Projectile, Life Steal).\nRedstone Block: Mining (Speed, Auto-Smelt).\nPrismarine Shard: Aquatic (Swim, Oxygen).",
    "book.randomattributes.guide.entry.special_catalysts.name": "Special Catalysts",
    "book.randomattributes.guide.entry.special_catalysts.desc": "Rare and dangerous reforging.",
    "book.randomattributes.guide.page.special.1": "Iron Block (Cleanse): Removes all attributes and resets the reforge cost.\n\nFermented Spider Eye (Cursed Sacrifice): Curses the item with one huge positive and one huge negative attribute. Extremely risky!",
    "book.randomattributes.guide.page.special.2": "Dragon's Breath (Awakening): Increases the maximum attribute slots by 1 (up to 5).\n\nEcho Shard (Echo Forging): Only fills empty slots. Has a 30% chance to permanently shatter the item!",
    "book.randomattributes.guide.entry.mechanics.name": "World Mechanics",
    "book.randomattributes.guide.entry.mechanics.desc": "How attributes spawn in the world.",
    "book.randomattributes.guide.page.mechanics.1": "Elite Mobs: Monsters have a 5% chance to spawn as glowing Elites. They possess gear with random attributes and drop them more often.\n\nDistance Scaling: Loot found further from spawn will have higher starting item levels.",
    "book.randomattributes.guide.entry.experimental_overview.name": "Experimental Rebalance",
    "book.randomattributes.guide.entry.experimental_overview.desc": "Hardcore mode details.",
    "book.randomattributes.guide.page.exp_overview.1": "Experimental mode is a hardcore rebalance that can be enabled in the config. It introduces hard caps, slot penalties, and makes leveling significantly slower based on item power.",
    "book.randomattributes.guide.entry.experimental_fatigue.name": "Conflicts & Penalties",
    "book.randomattributes.guide.entry.experimental_fatigue.desc": "Penalties to watch out for.",
    "book.randomattributes.guide.page.exp_fatigue.1": "Magic Conflict: If a random attribute is similar to a vanilla enchantment (e.g. Damage and Sharpness), its power is severely reduced.\n\nEnchantment Burden: Having vanilla enchantments slows down attribute leveling.",
    "book.randomattributes.guide.page.exp_fatigue.2": "Material Fatigue: As your weapon or armor loses durability, its attributes become weaker. Keep your gear repaired!",
    "book.randomattributes.guide.page.exp_fatigue.3": "Cleansing Scar: Using an Iron Block permanently removes 1 attribute slot.\n\nCurse Redemption: Leveling a cursed item eventually turns its negative penalty into a blessing!"
"@

$ruKeys = @"
    "book.randomattributes.guide.category.catalysts.name": "Катализаторы",
    "book.randomattributes.guide.category.advanced.name": "Продвинутые механики",
    "book.randomattributes.guide.category.experimental.name": "Экспериментальный режим",
    "book.randomattributes.guide.entry.leveling.name": "Прокачка предметов",
    "book.randomattributes.guide.entry.leveling.desc": "Как снаряжение становится сильнее.",
    "book.randomattributes.guide.page.leveling.1": "Когда вы получаете опыт, экипировка с атрибутами тоже получает опыт. При повышении уровня предмета его положительные атрибуты увеличиваются на 15%!",
    "book.randomattributes.guide.entry.basic_catalysts.name": "Базовые катализаторы",
    "book.randomattributes.guide.entry.basic_catalysts.desc": "Стандартные материалы для перековки.",
    "book.randomattributes.guide.page.basic.1": "Лазурит: Случайные атрибуты.\nСгусток магмы: Ближний бой (Урон, Скорость).\nСлеза гаста: Защита (Здоровье, Броня).\nМембрана фантома: Ловкость (Скорость, Скрытность).",
    "book.randomattributes.guide.page.basic.2": "Изумруд: Полезность (Удача, Магнит).\nОсколок аметиста: Магия (Снаряды, Вампиризм).\nБлок редстоуна: Шахтерство (Скорость, Автоплавка).\nОсколок призмарина: Вода (Плавание, Кислород).",
    "book.randomattributes.guide.entry.special_catalysts.name": "Особые катализаторы",
    "book.randomattributes.guide.entry.special_catalysts.desc": "Редкая и опасная перековка.",
    "book.randomattributes.guide.page.special.1": "Железный блок (Очищение): Удаляет все атрибуты и сбрасывает стоимость перековки.\n\nПаучий глаз (Проклятая жертва): Проклинает предмет огромным плюсом и огромным минусом. Крайне рискованно!",
    "book.randomattributes.guide.page.special.2": "Драконье дыхание (Пробуждение): Увеличивает максимум слотов атрибутов на 1 (до 5).\n\nОсколок эха (Эхо-ковка): Заполняет только пустые слоты. Имеет шанс 30% навсегда сломать предмет!",
    "book.randomattributes.guide.entry.mechanics.name": "Механики мира",
    "book.randomattributes.guide.entry.mechanics.desc": "Как атрибуты появляются в мире.",
    "book.randomattributes.guide.page.mechanics.1": "Элитные мобы: Монстры имеют шанс 5% появиться как светящаяся Элита. У них есть снаряжение с атрибутами, которое они чаще роняют.\n\nМасштабирование расстояния: Лут, найденный дальше от спавна, будет иметь более высокий стартовый уровень.",
    "book.randomattributes.guide.entry.experimental_overview.name": "Экспериментальный ребаланс",
    "book.randomattributes.guide.entry.experimental_overview.desc": "Детали хардкорного режима.",
    "book.randomattributes.guide.page.exp_overview.1": "Экспериментальный режим — это хардкорный ребаланс, который можно включить в конфиге. Он вводит жесткие лимиты, штрафы за слоты и значительно замедляет прокачку в зависимости от силы предмета.",
    "book.randomattributes.guide.entry.experimental_fatigue.name": "Конфликты и усталость",
    "book.randomattributes.guide.entry.experimental_fatigue.desc": "Штрафы, за которыми нужно следить.",
    "book.randomattributes.guide.page.exp_fatigue.1": "Магический конфликт: Если атрибут похож на ванильное зачарование (например, Урон и Острота), его сила сильно снижается.\n\nБремя чар: Наличие ванильных чар замедляет прокачку атрибутов.",
    "book.randomattributes.guide.page.exp_fatigue.2": "Усталость материала: По мере того как ваше оружие или броня теряет прочность, их атрибуты становятся слабее. Держите снаряжение починенным!",
    "book.randomattributes.guide.page.exp_fatigue.3": "Шрам очищения: Использование Железного блока навсегда удаляет 1 слот.\n\nИскупление проклятия: Прокачка проклятого предмета со временем превращает его негативный штраф в благословение!"
"@

$enPath = "src\main\resources\assets\randomattributes\lang\en_us.json"
$ruPath = "src\main\resources\assets\randomattributes\lang\ru_ru.json"

Add-LangKeys $enPath $enKeys
Add-LangKeys $ruPath $ruKeys
