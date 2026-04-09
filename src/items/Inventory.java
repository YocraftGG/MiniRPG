package items;

import java.util.ArrayList;
import java.util.List;

public class Inventory {
    private List<Item> items = new ArrayList<>();
    public void addItem(Item item) { items.add(item); }
    public void clearItems() {items.clear();}
    public void removeItems(Item item) {items.remove(item);}
    public List<Item> getItems() {
        return items;
    }
    public void showItems() { items.forEach(i -> System.out.println(i.getName())); }
}