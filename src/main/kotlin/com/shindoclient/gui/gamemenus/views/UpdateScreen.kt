package com.shindoclient.gui.gamemenus.views

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.ShindoMeta
import com.shindoclient.gui.gamemenus.MenuManager
import com.shindoclient.gui.gamemenus.GlideScreen
import com.shindoclient.management.remote.update.Update
import java.awt.Color
import java.lang.Exception

class UpdateScreen(manager: MenuManager?) : GlideScreen(manager, "Update Available") {
    var startX: Int = 15
    var startY: Int = 35
    var u: Update? = null

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        u = instance.getUpdateInstance()
        val nvg = instance.getNanoVGManager()
        nvg.setupAndDraw(Runnable { drawNanoVG(nvg, instance, mouseX, mouseY) })
    }

    private fun drawNanoVG(nvg: NanoVGManager, shindoInstance: Shindo, mouseX: Int, mouseY: Int) {
        val sr = ScaledResolution(mc)
        var posY = startY.toFloat()
        nvg.drawTextWithShadow("Ready to update?", startX.toFloat(), posY, -0x44000001, 5f, 16f, Fonts.MEDIUM)
        posY += nvg.getTextHeight("Ready to update?", 16f, Fonts.MEDIUM) + 4
        nvg.drawTextWithShadow("A new version of GlideClient is now available!", startX.toFloat(), posY, -0x44000001, 5f, 12f, Fonts.REGULAR)
        posY += nvg.getTextHeight("A new version of GlideClient is now available!", 12f, Fonts.REGULAR) + 4
        nvg.drawTextWithShadow(String.format("%s (%s) -> %s (%s)", ShindoMeta.VERSION_NUMBER, ShindoMeta.VERSION_IDENTIFIER, u!!.getVersionString(), u!!.getBuildID()), startX.toFloat(), posY, -0x44000001, 5f, 8f, Fonts.REGULAR)
        posY += 15f
        try {
            for (c in u!!.updateChangelog.getChangelogs()) {
                val tbSize = nvg.getTextBoxHeight(c.getText(), 8f, Fonts.MEDIUM, 250f)
                nvg.drawRoundedRect(startX.toFloat(), posY, 13f, 13f, 7f, c.getType().getColor())
                nvg.drawCenteredTextWithShadow(c.getType().getText(), startX + 6.5f, posY + 6.5f, -0x1, 5f, 7f, Fonts.LEGACYICON)
                nvg.drawTextBox(c.getText(), startX.toFloat() + 17f, posY + 4, 250f, Color.WHITE, 8f, Fonts.MEDIUM)
                posY += (tbSize + 12)
            }
        } catch (ignored: Exception) {
        }
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {} /*

	private void drawNanoVG(int mouseX, int mouseY, ScaledResolution sr, Glide instance, NanoVGManager nvg) {
		nvg.drawRect(0,0, sr.getScaledWidth(), sr.getScaledHeight(), new Color(0,0,0, 100));
		int acWidth = 220;
		int acHeight = 190;
		int acX = sr.getScaledWidth() / 2 - (acWidth / 2);
		int acY = sr.getScaledHeight() / 2 - (acHeight / 2);
		Update u = instance.getUpdateInstance();
		Blur.drawBlurMod(acX, acY, acWidth, acHeight, 8);
		nvg.drawRoundedRect(acX, acY, acWidth, acHeight, 8, this.getBackgroundColor());
		nvg.drawCenteredText("Update Available", acX + (acWidth / 2), acY + 12, Color.WHITE, 14, Fonts.MEDIUM);
		nvg.drawCenteredText("Would you like to update?", acX + (acWidth / 2), acY + 30, Color.WHITE, 9, Fonts.REGULAR);
		nvg.drawCenteredText(GlideMeta.VERSION_NUMBER + " -> " + u.getVersionString(), acX + (acWidth / 2), acY + 48, Color.WHITE, 9, Fonts.REGULAR);
		nvg.drawCenteredText(GlideMeta.VERSION_IDENTIFIER + " -> " + u.getBuildID(), acX + (acWidth / 2), acY + 60, Color.WHITE, 5, Fonts.REGULAR);
		nvg.drawRoundedRect(acX + acWidth/2 - 90, acY + acHeight - 64, 180, 20, 4.5F, this.getBackgroundColor());
		nvg.drawCenteredText("Go to update", acX + acWidth/2, acY + acHeight - 54 - (nvg.getTextHeight("Go to update", 9.5F, Fonts.REGULAR)/2), Color.WHITE, 9.5F, Fonts.REGULAR);
		nvg.drawRoundedRect(acX + acWidth/2 - 90, acY + acHeight - 32, 180, 20, 4.5F, this.getBackgroundColor());
		nvg.drawCenteredText("Maybe Later", acX + acWidth/2, acY + acHeight - 22 - (nvg.getTextHeight("Maybe Later", 9.5F, Fonts.REGULAR)/2), Color.WHITE, 9.5F, Fonts.REGULAR);
	}

	public void exitGui(){
		Glide instance = Glide.getInstance();
		instance.setUpdateNeeded(false);
		this.setCurrentScene(this.getSceneByClass(MainScene.class));
	}

	@Override
	public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
		if (mouseButton == 0) {
			ScaledResolution sr = new ScaledResolution(mc);
			int acWidth = 220;
			int acHeight = 190;
			int acX = sr.getScaledWidth() / 2 - (acWidth / 2);
			int acY = sr.getScaledHeight() / 2 - (acHeight / 2);
			Glide instance = Glide.getInstance();
			if (MouseUtils.isInside(mouseX, mouseY, acX + acWidth/2 - 90, acY + acHeight - 64, 180, 20)) {
				try{ Desktop.getDesktop().browse(new URI(instance.getUpdateInstance().getUpdateLink())); } catch (Exception ignored) {}
			}
			if (MouseUtils.isInside(mouseX, mouseY, acX + acWidth/2 - 90, acY + acHeight - 32, 180, 20)) {
				exitGui();
			}
		}
	}
     */
}
