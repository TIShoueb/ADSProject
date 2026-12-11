
# ============================================================
# HOW TO RUN (Windows Vivado, my setup)
# 1. In WSL:  cd ".../ADS1 class project/ADSProject/02_ALU" && sbt run
#    -> creates generated-src/ALU.v
# 2. In Vivado Tcl Console:
#      cd {C:/Users/toush/Desktop/emecs/4th sem/ADS1 class project/ADSProject/02_ALU}
#      source ./alu_sim.tcl
# 3. Script stops after xelab ("Built simulation snapshot top"),
#    because gcc warnings go to stderr and Tcl 'exec' treats that as an error.
#    -> run the simulation step manually (already inside build/):
#      exec -ignorestderr xsim top -testplusarg UVM_TESTNAME=alu_test -testplusarg UVM_VERBOSITY=UVM_FULL -runall
# 4. Result is in build/xsim.log (overwritten each run)
#      exec findstr /C:"Scoreboard summary" xsim.log
# NOTE: do NOT run from \\wsl.localhost\... (CMD can't handle UNC paths)
# ============================================================

file mkdir build
cd build
exec xvlog -sv -f ../src/test/uvm/compile_list.f -L uvm -define SIM_TIMEOUT=50000 ; 

exec xelab alu_tb -relax -L uvm -s top -timescale 1ns/1ps -v 2
exec xsim top \
    -testplusarg UVM_TESTNAME=alu_test \
    -testplusarg UVM_VERBOSITY=UVM_FULL \
    -runall \
    -wdb alu_dump.wdb
