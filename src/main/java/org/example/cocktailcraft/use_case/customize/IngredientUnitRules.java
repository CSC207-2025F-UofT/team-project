package org.example.cocktailcraft.use_case.customize;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;

import org.example.cocktailcraft.entity.RecipeIngredient;

/** Rejects clear mismatches while allowing the catalog's spoon and cup measures. */
final class IngredientUnitRules {
    private static final Set<String> SUGARS = Set.of(
            "sugar", "white sugar", "granulated sugar", "brown sugar", "caster sugar",
            "demerara sugar", "raw sugar", "powdered sugar", "icing sugar",
            "sugar cube", "sugar cubes",
            "糖", "砂糖", "白糖", "白砂糖", "细砂糖", "红糖", "粗砂糖", "糖粉", "方糖",
            "sucre", "sucre blanc", "sucre granulé", "sucre en poudre", "sucre roux",
            "sucre demerara", "sucre glace", "sucre en morceaux", "cassonade");
    private static final Set<String> DRY_INGREDIENTS = Set.of(
            "salt", "sea salt", "kosher salt", "table salt", "pepper", "black pepper", "ground pepper",
            "cinnamon powder", "ground cinnamon", "ground nutmeg", "cocoa powder",
            "matcha powder", "baking soda", "baking powder", "flour",
            "盐", "海盐", "食盐", "胡椒", "黑胡椒", "胡椒粉", "肉桂粉", "肉豆蔻粉", "可可粉",
            "抹茶粉", "小苏打", "泡打粉", "面粉",
            "sel", "sel de mer", "sel kasher", "sel de table", "poivre", "poivre noir", "poivre moulu",
            "cannelle moulue", "muscade moulue", "cacao en poudre", "matcha en poudre",
            "bicarbonate de soude", "levure chimique", "farine");
    private static final Set<String> PIECE_INGREDIENTS = Set.of(
            "apple", "arugula", "banana", "basil", "blackberries", "candied ginger",
            "celery", "chilli pepper", "chili pepper", "cilantro", "cinnamon", "cinnamon stick",
            "clove", "cocktail cherry", "cranberries", "cucumber", "egg", "ginger", "grapefruit",
            "grapes", "kiwi", "lemon", "lime", "mint", "mint leaf", "mint leaves", "olive", "olives",
            "orange", "peach", "pineapple", "rosemary", "sage", "star anise", "strawberry",
            "苹果", "芝麻菜", "香蕉", "罗勒", "黑莓", "糖渍姜", "芹菜", "辣椒", "香菜", "肉桂", "肉桂棒",
            "丁香", "鸡尾酒樱桃", "蔓越莓", "黄瓜", "鸡蛋", "姜", "西柚", "葡萄柚", "葡萄", "猕猴桃",
            "柠檬", "青柠", "薄荷", "薄荷叶", "橄榄", "橙子", "桃子", "菠萝", "迷迭香", "鼠尾草", "八角", "草莓",
            "pomme", "roquette", "banane", "basilic", "mûres", "gingembre confit", "céleri",
            "piment", "coriandre fraîche", "cannelle", "bâton de cannelle", "clou de girofle",
            "cerise à cocktail", "canneberges", "concombre", "œuf", "oeuf", "gingembre", "pamplemousse",
            "raisins", "citron", "citron vert", "menthe", "feuille de menthe", "feuilles de menthe",
            "pêche", "ananas", "romarin", "sauge", "anis étoilé", "fraise", "fraises");
    private static final Set<String> LIQUID_INGREDIENTS = Set.of(
            "water", "soda water", "club soda", "tonic water", "tonic", "milk", "cream", "honey",
            "beer", "ginger beer", "cola", "coffee", "espresso", "gin", "vodka", "rum", "tequila",
            "whisky", "whiskey", "brandy", "mezcal", "wine", "bitters", "absinthe", "sherry",
            "juice", "lemon juice", "lime juice", "orange juice", "grapefruit juice", "apple juice",
            "cranberry juice", "pineapple juice", "syrup", "simple syrup", "sugar syrup",
            "demerara syrup", "grenadine syrup", "maple syrup", "honey syrup", "agave syrup",
            "水", "苏打水", "汤力水", "牛奶", "奶油", "蜂蜜", "啤酒", "姜汁啤酒", "可乐", "咖啡", "浓缩咖啡",
            "金酒", "伏特加", "朗姆酒", "龙舌兰酒", "威士忌", "白兰地", "梅斯卡尔", "葡萄酒", "苦精",
            "苦艾酒", "雪莉酒", "果汁", "柠檬汁", "青柠汁", "橙汁", "西柚汁", "苹果汁", "蔓越莓汁",
            "菠萝汁", "糖浆", "德梅拉拉糖浆", "红石榴糖浆", "枫糖浆", "蜂蜜糖浆", "龙舌兰糖浆",
            "eau", "eau gazeuse", "eau tonique", "lait", "crème", "miel", "bière", "bière de gingembre",
            "café", "rhum", "vin", "amer à cocktail", "xérès", "jus", "jus de citron", "jus de citron vert",
            "jus d'orange", "jus de pamplemousse", "jus de pomme", "jus de pommes", "jus de canneberge",
            "jus d'ananas", "sirop", "sirop simple", "sirop de sucre", "sirop de sucre demerara",
            "sirop de grenadine", "sirop d'érable", "sirop de miel", "sirop d'agave");
    private static final Set<String> LIQUID_VOLUME_UNITS = Set.of(
            "ml", "milliliter", "milliliters", "millilitre", "millilitres", "毫升",
            "cl", "centiliter", "centiliters", "centilitre", "centilitres", "厘升",
            "dl", "deciliter", "deciliters", "decilitre", "decilitres", "décilitre", "décilitres", "分升",
            "l", "liter", "liters", "litre", "litres", "升",
            "fl oz", "fl. oz", "fluid ounce", "fluid ounces", "液盎司", "液量盎司", "oz liq",
            "once liquide", "onces liquides");
    private static final Set<String> SOLID_PIECE_UNITS = Set.of(
            "slice", "slices", "wedge", "wedges", "sprig", "sprigs", "leaf", "leaves", "cube", "cubes",
            "stalk", "stalks", "stick", "sticks", "pinch", "pinches",
            "片", "角", "枝", "片叶", "叶", "块", "根", "撮",
            "tranche", "tranches", "quartier", "quartiers", "brin", "brins", "feuille", "feuilles",
            "tige", "tiges", "bâton", "bâtons", "pincée", "pincées");

    private IngredientUnitRules() {
    }

    static String validate(RecipeIngredient ingredient) {
        String name = normalize(ingredient.getName());
        String unit = normalize(ingredient.getUnit()).replaceFirst("\\.$", "");
        if (LIQUID_VOLUME_UNITS.contains(unit)) {
            if (SUGARS.contains(name)) {
                return "Use grams (g) or a spoon measure for dry sugar.";
            }
            if (DRY_INGREDIENTS.contains(name)) {
                return "Use grams (g) or a spoon measure for a dry ingredient.";
            }
            if (PIECE_INGREDIENTS.contains(name)) {
                return "Use grams (g) or count the pieces for a solid ingredient.";
            }
        }
        if (SOLID_PIECE_UNITS.contains(unit) && LIQUID_INGREDIENTS.contains(name)) {
            return "Use a liquid measure such as milliliters (ml) or drops.";
        }
        return null;
    }

    private static String normalize(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFKC)
                .strip().toLowerCase(Locale.ROOT).replace('’', '\'');
    }
}
