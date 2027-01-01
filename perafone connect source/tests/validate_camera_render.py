from pathlib import Path
import json
root=Path(__file__).resolve().parents[1]
src=root/'src/main/java/com/perafone/calls'
mix=json.loads((root/'src/main/resources/perafone_calls.mixins.json').read_text())
assert 'LiveFrameCaptureMixin' not in mix['client']
assert 'NativeCameraMixin' not in mix['client']
assert not (src/'mixin/NativeCameraMixin.java').exists()
assert 'CameraControls.draw' in (src/'mixin/PeraOSMixin.java').read_text()
assert 'CameraControls.click' in (src/'mixin/PeraScreenTouchMixin.java').read_text()
assert 'camera".equals(app.id())' in (src/'CameraControls.java').read_text()
assert not (src/'mixin/LiveFrameCaptureMixin.java').exists()
s=(src/'CameraRenderEvents.java').read_text()
for expected in ['RenderGuiEvent.Pre','EventPriority.LOWEST','Dist.CLIENT','mc.level==null','mc.player==null','CameraRecording.running()','CameraRecording.afterWorld()','screen.canCapture()','LiveVideoClient.afterWorld()']:
    assert expected in s,expected
for p in src.rglob('*.java'):
    assert 'import net.irisshaders.' not in p.read_text(),p
    assert 'import net.caffeinemc.' not in p.read_text(),p
print('Camera pre-HUD hook, client-only gating and absence of shader-specific hard dependencies verified')
