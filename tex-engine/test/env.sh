# Confine the bundled pdfTeX to tex-engine/texmf: no system TeX, no font generation.
R="C:/Source/Repos/team-project/tex-engine"
export TEXMFCNF="$R/texmf/web2c"
export TEXMF="$R/texmf"
export TEXMFDIST="$R/texmf" TEXMFLOCAL="" TEXMFHOME="" TEXMFSYSCONFIG="" TEXMFCONFIG="" TEXMFAUXTREES=""
export TEXMFVAR="$R/test/var" TEXMFSYSVAR="$R/test/var"
export TEXFORMATS="$R/test"
export MKTEXTFM=0 MKTEXPK=0 MKTEXFMT=0 MKTEXMF=0
export PDFTEX="$R/windows/pdftex.exe"
