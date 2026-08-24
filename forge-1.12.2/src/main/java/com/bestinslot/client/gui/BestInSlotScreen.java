package com.bestinslot.client.gui;

import com.bestinslot.client.query.AttributeQueryProvider;
import com.bestinslot.client.query.CategorizedItem;
import com.bestinslot.client.query.ItemCategory;
import com.bestinslot.client.query.ItemQueryProvider;
import com.bestinslot.client.query.SortCriteria;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/** The legacy 1.12.2 screen implementation, using GuiScreen and GuiButton. */
public final class BestInSlotScreen extends GuiScreen {
    private static final int PADDING = 8;
    private static final int TAB_HEIGHT = 20;
    private static final int SORT_BAR_HEIGHT = 20;
    private static final int ROW_HEIGHT = 22;
    private static final int ICON_SIZE = 16;
    private static final int CATEGORY_NAV_WIDTH = 30;
    private static final int PREVIOUS_CATEGORY_BUTTON = 100;
    private static final int CURRENT_CATEGORY_BUTTON = 101;
    private static final int NEXT_CATEGORY_BUTTON = 102;
    private static final int SORT_BUTTON_BASE = 200;
    private static final SortCriteria[] ARMOR_SORTS = {
            SortCriteria.ARMOR, SortCriteria.ARMOR_TOUGHNESS, SortCriteria.DURABILITY
    };

    private final ItemQueryProvider queryProvider = new AttributeQueryProvider();
    private ItemCategory currentCategory = ItemCategory.MELEE_WEAPONS;
    private SortCriteria currentSort = currentCategory.getDefaultSort();
    private boolean ascending;
    private List<CategorizedItem> items = Collections.emptyList();
    private int scrollOffset;
    private int contentLeft;
    private int contentTop;
    private int contentWidth;
    private int contentHeight;
    private int visibleRows;

    @Override
    public void initGui() {
        contentWidth = Math.min(360, width - PADDING * 2);
        contentHeight = height - PADDING * 2;
        contentLeft = (width - contentWidth) / 2;
        contentTop = PADDING;
        visibleRows = Math.max(1, (contentHeight - TAB_HEIGHT - SORT_BAR_HEIGHT - PADDING) / ROW_HEIGHT);
        rebuildButtons();
        refreshItems();
    }

    private void rebuildButtons() {
        buttonList.clear();
        buttonList.add(new GuiButton(PREVIOUS_CATEGORY_BUTTON, contentLeft, contentTop,
                CATEGORY_NAV_WIDTH, TAB_HEIGHT, "<"));
        GuiButton categoryButton = new GuiButton(CURRENT_CATEGORY_BUTTON, contentLeft + CATEGORY_NAV_WIDTH, contentTop,
                contentWidth - CATEGORY_NAV_WIDTH * 2, TAB_HEIGHT, currentCategory.getDisplayName());
        categoryButton.enabled = false;
        buttonList.add(categoryButton);
        buttonList.add(new GuiButton(NEXT_CATEGORY_BUTTON, contentLeft + contentWidth - CATEGORY_NAV_WIDTH, contentTop,
                CATEGORY_NAV_WIDTH, TAB_HEIGHT, ">"));

        SortCriteria[] sorts = getApplicableSorts();
        int sortWidth = contentWidth / sorts.length;
        for (int index = 0; index < sorts.length; index++) {
            SortCriteria sort = sorts[index];
            String label = sort.getDisplayName();
            if (sort == currentSort) {
                label += ascending ? " ^" : " v";
            }
            int x = contentLeft + index * sortWidth;
            int buttonWidth = index == sorts.length - 1 ? contentWidth - index * sortWidth : sortWidth;
            buttonList.add(new GuiButton(SORT_BUTTON_BASE + index, x, contentTop + TAB_HEIGHT,
                    buttonWidth, SORT_BAR_HEIGHT, fitButtonLabel(label, buttonWidth)));
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == PREVIOUS_CATEGORY_BUTTON || button.id == NEXT_CATEGORY_BUTTON) {
            cycleCategory(button.id == PREVIOUS_CATEGORY_BUTTON ? -1 : 1);
            return;
        }

        SortCriteria[] sorts = getApplicableSorts();
        if (button.id >= SORT_BUTTON_BASE && button.id < SORT_BUTTON_BASE + sorts.length) {
            SortCriteria selected = sorts[button.id - SORT_BUTTON_BASE];
            if (selected == currentSort) {
                ascending = !ascending;
            } else {
                currentSort = selected;
                ascending = false;
            }
            scrollOffset = 0;
            rebuildButtons();
            refreshItems();
        }
    }

    private void cycleCategory(int direction) {
        ItemCategory[] categories = ItemCategory.values();
        int index = (currentCategory.ordinal() + direction + categories.length) % categories.length;
        currentCategory = categories[index];
        currentSort = currentCategory.getDefaultSort();
        ascending = false;
        scrollOffset = 0;
        rebuildButtons();
        refreshItems();
    }

    private SortCriteria[] getApplicableSorts() {
        switch (currentCategory) {
            case HELMET:
            case CHESTPLATE:
            case LEGGINGS:
            case BOOTS:
                return ARMOR_SORTS;
            default:
                return currentCategory.getApplicableSorts();
        }
    }

    private String fitButtonLabel(String label, int buttonWidth) {
        int maxWidth = Math.max(0, buttonWidth - 8);
        if (fontRenderer.getStringWidth(label) <= maxWidth) {
            return label;
        }
        return fontRenderer.trimStringToWidth(label, maxWidth);
    }

    private void refreshItems() {
        items = queryProvider.query(currentCategory, currentSort, ascending);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();

        int listTop = contentTop + TAB_HEIGHT + SORT_BAR_HEIGHT;
        int listBottom = contentTop + contentHeight;
        drawRect(contentLeft, listTop, contentLeft + contentWidth, listBottom, 0xCC000000);

        int maxScroll = Math.max(0, items.size() - visibleRows);
        scrollOffset = Math.min(scrollOffset, maxScroll);
        SortCriteria[] sorts = getApplicableSorts();
        ItemStack hoveredStack = ItemStack.EMPTY;

        for (int row = 0; row < visibleRows && row + scrollOffset < items.size(); row++) {
            CategorizedItem entry = items.get(row + scrollOffset);
            int rowY = listTop + row * ROW_HEIGHT + 2;
            int rowX = contentLeft + 4;
            if (row % 2 == 0) {
                drawRect(contentLeft, rowY - 2, contentLeft + contentWidth, rowY + ROW_HEIGHT - 2, 0x20FFFFFF);
            }

            String rank = String.valueOf(row + scrollOffset + 1) + ".";
            fontRenderer.drawString(rank, rowX, rowY + 4, 0x888888);
            rowX += fontRenderer.getStringWidth("000.") + 2;

            itemRender.renderItemAndEffectIntoGUI(entry.getStack(), rowX, rowY);
            int iconX = rowX;
            int iconY = rowY;
            rowX += ICON_SIZE + 4;

            String name = entry.getStack().getDisplayName();
            int nameMaxWidth = contentWidth / 3;
            while (fontRenderer.getStringWidth(name + "...") > nameMaxWidth && name.length() > 1) {
                name = name.substring(0, name.length() - 1);
            }
            if (!name.equals(entry.getStack().getDisplayName())) {
                name += "...";
            }
            fontRenderer.drawString(name, rowX, rowY + 4, 0xFFFFFF);
            rowX += nameMaxWidth + 8;

            int statColumnWidth = (contentLeft + contentWidth - rowX) / Math.max(sorts.length, 1);
            for (int index = 0; index < sorts.length; index++) {
                String value = entry.getFormattedStat(sorts[index]);
                int statX = rowX + index * statColumnWidth;
                fontRenderer.drawString(value, statX + (statColumnWidth - fontRenderer.getStringWidth(value)) / 2,
                        rowY + 4, 0xAAFFAA);
            }

            if (mouseX >= iconX && mouseX < iconX + ICON_SIZE && mouseY >= iconY && mouseY < iconY + ICON_SIZE) {
                hoveredStack = entry.getStack();
            }
        }

        if (items.size() > visibleRows) {
            int scrollbarX = contentLeft + contentWidth - 4;
            int scrollAreaHeight = listBottom - listTop;
            int thumbHeight = Math.max(10, scrollAreaHeight * visibleRows / items.size());
            int thumbY = listTop + (scrollAreaHeight - thumbHeight) * scrollOffset / maxScroll;
            drawRect(scrollbarX, listTop, scrollbarX + 4, listBottom, 0x40FFFFFF);
            drawRect(scrollbarX, thumbY, scrollbarX + 4, thumbY + thumbHeight, 0xAAFFFFFF);
        }

        String count = items.size() + " items";
        fontRenderer.drawString(count, contentLeft + contentWidth - fontRenderer.getStringWidth(count) - 6,
                listBottom - 12, 0x666666);

        super.drawScreen(mouseX, mouseY, partialTicks);
        if (!hoveredStack.isEmpty()) {
            renderToolTip(hoveredStack, mouseX, mouseY);
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            int maxScroll = Math.max(0, items.size() - visibleRows);
            int direction = wheel > 0 ? -3 : 3;
            scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset + direction));
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
