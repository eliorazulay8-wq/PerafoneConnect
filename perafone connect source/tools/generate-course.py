"""Build the in-game written book and playable Studio templates from course source."""
import json, pathlib, re, zipfile, io
from PIL import Image
root=pathlib.Path(__file__).resolve().parents[1]
examples=sorted((root/'examples').glob('*.pera'))
# Conservative default-font estimate: exact ASCII pixel widths are checked
# separately against Minecraft's font atlas when available.
def width(s):
    return sum(2 if c in "!i.,:;'" else 4 if c in ' lI[]t' else 5 if c in 'fk{}()<>*' else 7 if c in '@~' else 6 for c in s)
def wrap_count(line):
    if not line:return 1
    # Count word wrapping, including long tokens.
    out=1; n=0
    for word in re.findall(r'\S+|\s+',line):
        q=width(word)
        if n+q<=112:n+=q;continue
        if word.isspace():out+=1;n=0;continue
        if n:out+=1;n=0
        for c in word:
            cw=width(c)
            if n+cw>112:out+=1;n=0
            n+=cw
    return out
def lines(s):return sum(wrap_count(l) for l in s.split('\n'))
pages=[]; chapters=[]
def page(title,body):
    s=title+'\n\n'+body
    if lines(s)>14:
        raise RuntimeError(f'Page too tall ({lines(s)}): {title}: {body}')
    pages.append(s)
def chapter(title):
    chapters.append((title,len(pages)+1))
def code_pages(title,name):
    code=(root/'examples'/name).read_text().strip().splitlines()
    chunk=[]; part=1
    for line in code:
        proposed=f'{title} {part}\n\n'+'\n'.join(chunk+[line])
        if lines(proposed)>13 and chunk:
            page(f'{title} {part}','\n'.join(chunk));part+=1;chunk=[]
        chunk.append(line)
    if chunk:page(f'{title} {part}','\n'.join(chunk))
# Reserve 2 TOC pages; fill after assigning all sections.
pages.extend(['',''])
chapter('Start here')
page('01 / Welcome','Learn to design, code, test and publish games. No previous coding experience needed.\n\nTry each exercise before moving on. Use the laptop for a larger editor.')
page('Open the editor','Place a Pera Developer Laptop. Right-click, then choose Studio.\n\nOn a phone, unlock it and open PeraStore > Studio.\n\nBoth run the same language.')
page('Run your code','Studio: type or paste code. Press Preview. Play on the virtual phone canvas. Back returns to your code.\n\nReset restarts the game. Save app creates a private app.')
page('Find lesson games','Press Template repeatedly until the named example appears. You can also find lesson titles in PeraStore and use Edit a copy.\n\nChange the code freely.')
page('What is a game?','A game has a goal, rules, input and feedback. Example: tap a target, score one point, move the target.\n\nStart small. Add one feature, then test it.')
page('Two language modes','Simple mode builds utility apps and built-in games.\n\nAdvanced mode uses script, variables, drawing and events for your own rules.\n\nBoth use .pera files.')
chapter('Simple mode')
page('02 / First app','Try First Counter. Type the complete example on the next page or load its template.\n\nEach command is on its own line. app sets the name. color sets the header.')
code_pages('First Counter','01-First-Counter.pera')
page('Simple buttons','button Add|add 1\nbutton Reset|reset\nbutton Hint|say Try again\n\nUse | to separate the label and action. add -1 subtracts one.')
page('Simple games','app My Tap Game\ngame tap 20\n\nChange 20 to any whole number from 5 to 60 (seconds). Other games: game memory and game dodge.')
page('Quiz game','app My Quiz\ngame quiz\nquestion 2+2?|3|4|5|2\n\nThe last number is the correct answer position (1, 2 or 3). Use 1-5 question lines.')
page('Practice 1','Create a counter with +5 and -5 buttons and reset.\n\nThen create a 30-second tap game. Preview both.\n\nSimple limit: 30 lines, 4 text lines, 5 buttons.')
chapter('Script basics')
page('03 / Advanced','Start every custom game with these lines:\n\napp My Game\ncolor #264F70\nscript\nvar score = 0\n\nAdd at least one event.')
page('Events','on start\n  set score = 0\nend\n\nstart runs once when the game starts or resets. Events begin with on and finish with end.')
page('Event types','on start: initialize\non draw: render\non tick: update (~10/s)\non tap: touch or click\non key: keyboard\n\nDefine each event at most once. Missing events do nothing.')
page('Variables','var score = 0\nvar hp = 3\nvar title = "Ready"\n\nDeclare var at top level after script, not inside an event. A variable remembers its current value.')
page('Change a variable','on tap\n  set score = score + 1\nend\n\nset changes an existing variable. The right side is evaluated first. Do not declare the same var twice.')
page('Names and values','Use letters, numbers and _ in names. Begin with a letter or _. Case matters. Integers, strings and true/false are supported.\n\nNo decimals or arrays.')
page('Arithmetic','+ add, - subtract\n* multiply, / divide\n% remainder\n\n7 / 2 = 3 (integer)\n7 % 2 = 1\n2 + 3 * 4 = 14\n(2 + 3) * 4 = 20')
page('Strings','var label = "Score: "\n\n"Score: " + 5 produces "Score: 5". Text uses double quotes.\n\nstr(5) converts a value to text. Text is limited to 256 characters.')
page('Conditions','if score >= 10\n  set score = 0\nelse\n  set score = score + 1\nend\n\nOnly one branch runs. else is optional.')
page('Compare values','== equal, != not equal\n< less, > greater\n<= at most, >= at least\n\nUse == to compare, = with var or set. true acts as 1; false acts as 0.')
page('Boolean logic','and: both are true\nor: either is true\nnot: reverses truth\n\nif hp > 0 and score >= 10\n  set hp = hp + 1\nend\n\n! also means not.')
page('Write clean code','// This is a comment\n\nPut comments on their own lines. Empty lines and indentation are allowed. Indent inside events and if blocks to see which end closes them.')
chapter('Graphics and input')
page('04 / Canvas','The drawing area is 140 x 200. (0,0) is top-left. X grows right, Y grows down.\n\nRight edge: x=140. Bottom: y=200. Draw inside the area.')
page('Draw text','on draw\n  text 5,5,"Hello","#FFFFFF"\nend\n\nArguments: x,y,message,color. Use one code line even if the book wraps it.')
page('Draw shapes','on draw\n  rect 10,30,40,20,"#00FF00"\nend\n\nArguments: x,y,width,height,color. This draws a green rectangle.')
page('Choose colors','Hex is #RRGGBB.\n#FF0000 red\n#00FF00 green\n#0000FF blue\n#FFFFFF white\n#000000 black\n#FFD060 gold\nMix values from 00 to FF.')
page('Draw layers','draw clears old shapes. Draw the background first, objects next and text on top. Later shapes cover earlier ones.\n\nKeep draw for graphics; change game state in tick or input.')
page('Inputs','touch_x, touch_y: last tap coordinates.\nkey: last key code.\nticks: update counter.\nwidth: 140. height: 200.\n\nThese names are read-only.')
page('Tap a rectangle','A tap is inside a rectangle when x is at least its left and less than its right, and y is at least its top and less than its bottom.\n\nUse two nested if checks.')
page('Project: Tap Trainer','Goal: tap the green box to score. Touch outside should do nothing.\n\nLoad Tap Trainer or type the code on the following pages. Book wrapping is not a new code line.')
code_pages('Tap Trainer','02-Tap-Trainer.pera')
page('Try it yourself','Make the box 60 wide, change its color, and give 2 points per tap. Update the right-edge check to match the new width.\n\nTest all four edges.')
chapter('Time and movement')
page('05 / Time','on tick runs about every 100 ms while the game is rendered (~10 times/sec). It is not an exact clock.\n\nUse ticks or your own counter for timers.')
page('Make motion','var y = 0\non tick\n  set y = y + 3\nend\non draw\n  rect 40,y,20,20,"#FFFFFF"\nend\n\nAdd a boundary check.')
page('Boundaries','if y >= 200\n  set y = 0\nend\n\nKeep objects on screen using clamp. A 20-wide player can move from 0 to 120.')
page('Math helpers','min(5,9) = 5\nmax(5,9) = 9\nabs(-8) = 8\nclamp(150,0,120) = 120\nrandom(0,5): 0..5\nstr(42): "42"\n\nrandom includes both ends.')
page('Randomness','Random positions make a game different each time. For a 20x20 object: random(0,120) for X and random(25,180) for Y.\n\nReserve space for score text.')
page('Functions','function move()\n  set x = random(0,120)\nend\n\nUse call move() in an event or another function. Define functions at top level.')
page('Function arguments','function add(n)\n  set score = score + n\nend\n\non tap\n  call add(5)\nend\n\nParameters are local. No return values.')
page('Repeat loop','repeat 5\n  set score = score + 1\nend\n\nThis runs five times. repeat must be 0 to 128.\n\nUse repeat for grids, patterns and counted tasks.')
page('While loop','while score < 10\n  set score = score + 1\nend\n\nA while loop checks its condition each time. It must finish within 128 iterations or the game pauses.')
page('Nested loops','Use repeat inside repeat to draw rows and columns. Reset the X variable at the start of each row. Do not exceed 120 draw commands.\n\nTry Grid Painter later.')
chapter('Timed game')
page('06 / Timed Rush','Build a 10-second target game. Each hit moves the target and adds a point. The timer stops the game.\n\n100 update ticks is about 10 seconds.')
code_pages('Timed Rush','03-Timed-Rush.pera')
page('Review the game','move chooses a new target. tick reduces left while positive. draw shows the countdown. tap checks the target only if time remains.\n\n(left+9)/10 rounds up.')
page('Practice 2','Change left to 200 for ~20 seconds. Make targets 15x15 and update every matching bound. Add a 5-point bonus for smaller targets.\n\nTest the time-up screen.')
chapter('Game mechanics')
page('07 / Controls','Use on tap for touch controls. For example set px = clamp(touch_x-10,0,120) centers a 20-wide player under your finger.')
page('Keyboard input','on key\n  if key == 263\n    set px = px - 10\n  end\nend\n\n263 = Left, 262 = Right, 65 = A, 68 = D, 32 = Space.')
page('Key notes','265 = Up, 264 = Down, 87 = W, 83 = S. Keyboard events are presses, not key-up events. Use tap controls too for phones.\n\nTest both device types.')
page('Collision 1','Two rectangles overlap if their X ranges AND Y ranges overlap. A 20-wide player at px overlaps enemy X at ex if ex < px+20 and ex+20 > px.')
page('Collision 2','For Y, use ey < py+20 and ey+20 > py. Combine both tests.\n\nTouching edges alone do not collide. On hit, reduce hp and respawn the enemy.')
page('Game states','Use hp > 0 as a playing condition. When hp reaches 0: stop movement, display GAME OVER and allow a restart.\n\nA restart sets values and spawns objects.')
page('Difficulty','Increase speed as score rises. For example min(12,3+score/3) caps speed at 12.\n\nAlways test that the player has time to react.')
page('High scores','var best = 0\nset best = max(best,score)\n\nDo not reset best on an in-game restart. It is only remembered while this runtime is open. There is no persistent script save API.')
chapter('Complete game')
page('08 / Sky Runner','Dodge falling blocks. Tap or press arrows to move. Avoid collisions to earn points. Lose 3 HP and restart.\n\nRead the complete code across the next pages.')
code_pages('Sky Runner','04-Sky-Runner.pera')
page('Understand Sky Runner','Player: px,py. Enemy: ex,ey. spawn resets enemy. restart resets the round, not best. tick moves the enemy, checks collisions and handles passing the bottom.')
page('Understand controls','draw shows current score, health and players. tap moves the player or restarts. key moves left/right. Each input is bounded to 0..120.')
page('Practice 3','Add more HP, change colors and speed. Try a faster obstacle. For a smaller player, change its draw width, movement bounds and collision checks together.')
chapter('Advanced patterns')
page('09 / Grid Painter','A grid uses rows and columns. Integer division can snap taps to tiles: (touch_x/20)*20.\n\nOpen Grid Painter to see the full example.')
code_pages('Grid Painter','05-Grid-Painter.pera')
page('Plan larger games','Sketch the screen. List variables, inputs, rules, and conditions. Then implement one feature at a time.\n\nFor multiple enemies, use separate variables and reusable functions; arrays unavailable.')
page('Game design exercise','Make a coin collector: random coin position, player tap, score, timer, health, game over and restart. Start with Timed Rush. Add one feature at a time.')
chapter('Debug and publish')
page('10 / Debugging','Preview often. Fix syntax errors before adding features. Unexpected token usually means a typo or missing comma/quote. Missing end means a block is not closed.')
page('Runtime problems','Script paused means the code stopped after an error. Unknown variable: declare it first. Division by zero: check denominator. Check all loops can finish.')
page('Debug with text','text 4,4,"X: "+px,"#FFFFFF"\n\nTemporarily draw values to see what changes. Test minimum/maximum coordinates, loss, restart, repeated taps and time-out.')
page('Limits 1','Max 12,000 characters, 260 meaningful lines, 64 variables, 16 functions, 8 arguments per function.\n\nNames up to 24 chars. App titles up to 26 chars.')
page('Limits 2','Per event: 1500 steps, 120 draw commands, loops max 128, call depth 8. Block depth 12. Numbers bounded to +/-1,000,000. Keep code small.')
page('Save files','Studio > Save .pera. Choose a name. The file stays in perafone_scripts inside your Minecraft instance. Files lets you find and edit it later. Do not use .java.')
page('Share an app','Preview > Back to Studio > Save app. Open its detail page and Publish. Other phones/laptops in the same world/server can find the app in PeraStore.')
page('Updates & safety','Edit a copy to make a new version. Publish the new listing. Players install it themselves.\n\nScripts cannot run Java, network requests, commands or read PC files.')
page('AI help','Use AI Build for ideas or code. Host must configure OPENAI_API_KEY and allow access. Never put your key in script code. Review the generated code before publishing.')
page('Final challenge','Create a new game with score, timer or HP, touch input, graphics, collision or a win rule, and restart. Test it on a phone and laptop, then publish it.\n\nYou are a Pera developer!')
page('Reference: structure','app Name\ncolor #RRGGBB\nscript\nvar name = value\non draw\n  text 0,0,"Hi","#FFFFFF"\nend\n\nAll event/function/if/loop blocks end in end.')
page('Reference: statements','var, set, on, function, call, if, else, end, repeat, while, text, rect.\n\nEvents: start, tick, draw, tap, key. Built-ins: abs, min, max, clamp, random, str.')
chapter('Java Runtime')
page('11 / Java Runtime','Open Java in PeraStore or Java Runtime on the laptop. Java Studio uses the real JDK compiler. Configure Minecraft to use a full JDK 21+. Build, then approve your app.')
page('Create 3D games','Choose 3D project for Prism Runner. Java PeraGame supports canvas graphics and 3D meshes, keyboard and touch. Java files and sockets work normally. Save source and build versions.')
page('Java safety','Local Java apps run in your Minecraft JVM with your PC permissions. Only approve code you trust. Store .pera apps stay sandboxed. Standalone games need their own runtime.')
# Build TOC, using page labels and actual page numbers.
for i,group in enumerate([chapters[:5],chapters[5:]]):
    body='\n'.join(f'{n}  {name}' for name,n in group)
    pages[i]='PERASCRIPT ACADEMY\n\n'+('Course contents\n' if i==0 else 'Contents continued\n')+body
    if lines(pages[i])>14:raise RuntimeError(f'TOC {i}: {lines(pages[i])}')
assert len(pages)<=100,len(pages)
# Source generated with JSON string quoting (ASCII escaped like Java literals).
def j(s):return json.dumps(s,ensure_ascii=True)
out=root/'src/main/java/com/perafone/calls/PeraCourse.java'
out.write_text('package com.perafone.calls;\n/** Generated course. Edit tools/generate-course.py and examples to update. */\nfinal class PeraCourse {\n    static final String[] PAGES={\n        '+',\n        '.join(map(j,pages))+'\n    };\n    static final String[] EXAMPLES={\n        '+',\n        '.join(j(f.read_text().strip()) for f in examples)+'\n    };\n    static String[] templates(String... basic){String[] all=java.util.Arrays.copyOf(basic,basic.length+EXAMPLES.length);System.arraycopy(EXAMPLES,0,all,basic.length,EXAMPLES.length);return all;}\n    private PeraCourse(){}\n}\n')
(root/'examples'/'COURSE-BOOK.txt').write_text('\n\n'.join(f'--- PAGE {i+1} ---\n{p}' for i,p in enumerate(pages))+'\n')
print(f'{len(pages)} pages, {len(examples)} executable course examples; max {max(map(lines,pages))} estimated lines per page')
