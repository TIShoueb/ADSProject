// ADS I Class Project
// Chisel Introduction
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 18/10/2022 by Tobias Jauch (@tojauch)

package readserial

import chisel3._
import chisel3.util._


/** controller class */
class Controller extends Module{
  
  val io = IO(new Bundle {
    /* 
     * TODO: Define IO ports of a the component as stated in the documentation
     */
    val reset_n = Input(Bool())
    val rdx = Input(UInt (1.W))
    val valid = Output(Bool())
    val cnt_en = Output(Bool())
    val cnt_set = Input(Bool())
    })
  // internal variables
  /* 
   * TODO: Define internal variables (registers and/or wires), if needed
   */

  val valid_reg = RegInit(false.B)
  val cnt_en_reg = RegInit(false.B)

  io.cnt_en := cnt_en_reg
  io.valid := valid_reg
  
  // state machine
  /* 
   * TODO: Describe functionality if the controller as a state machine
   */

  val sIdle :: sReceive :: Nil = Enum(2)
  val state = RegInit(sIdle)
  when(io.reset_n === false.B) {
    state := sIdle
    valid_reg := false.B
    cnt_en_reg := false.B
  } .otherwise {
    switch(state) {
      is(sIdle) {
        valid_reg := false.B
        cnt_en_reg := false.B
        when(io.rdx === 0.U) { // start bit detected
          state := sReceive
          cnt_en_reg := true.B
        }
      }
      is(sReceive) {
        when(io.cnt_set) { // end of transmission (idle)
          state := sIdle
          valid_reg := true.B // data is valid after receiving 8 bits
          cnt_en_reg := false.B
        }
      }
    }
  }


}


/** counter class */
class Counter extends Module{
  
  val io = IO(new Bundle {
    /* 
     * TODO: Define IO ports of a the component as stated in the documentation
     */
    val reset_n = Input(Bool())
    val cnt_en = Input(Bool())
    val cnt_set = Output(Bool()) 
    })

  // internal variables
  /* 
   * TODO: Define internal variables (registers and/or wires), if needed
   */
  val counter = RegInit(0.U(3.W)) // 3 bits to count from 0 to 7
  
  io.cnt_set := io.cnt_en && counter === 7.U // set when counter reaches 7

  // state machine
  /* 
   * TODO: Describe functionality if the counter as a state machine
   */

  when(io.reset_n === false.B) {
    counter := 0.U
  } .elsewhen(io.cnt_en) {
    counter := counter + 1.U        // 7 + 1 wraps back to 0 by itself
  }


}

/** shift register class */
class ShiftRegister extends Module{
  
  val io = IO(new Bundle {
    /* 
     * TODO: Define IO ports of a the component as stated in the documentation
     */
    val rdx = Input(UInt (1.W))
    val data = Output(UInt (8.W))
    })

  // internal variables
  /* 
   * TODO: Define internal variables (registers and/or wires), if needed
   */
  
  val shift_reg = RegInit(0.U(8.W)) // 8 bits to store the received data
  io.data := shift_reg

  // functionality
  /* 
   * TODO: Describe functionality if the shift register
   */
  shift_reg := Cat(shift_reg(6,0), io.rdx) // shift in the received bit
}

/** 
  * The last warm-up task deals with a more complex component. Your goal is to design a serial receiver.
  * It scans an input line (“serial bus”) named rdx for serial transmissions of data bytes. A transmission 
  * begins with a start bit ‘0’ followed by 8 data bits. The most significant bit (MSB) is transmitted first. 
  * There is no parity bit and no stop bit. After the last data bit has been transferred a new transmission 
  * (beginning with a start bit, ‘0’) may immediately follow. If there is no new transmission the bus line 
  * goes high (‘1’, this is considered the “idle” bus signal). In this case the receiver waits until the next 
  * transmission begins. The outputs of the design are an 8-bit parallel data signal and a valid signal. 
  * The valid signal goes high (‘1’) for one clock cycle after the last serial bit has been transmitted, 
  * indicating that a new data byte is ready.
  */
class ReadSerial extends Module{
  
  val io = IO(new Bundle {
    /* 
     * TODO: Define IO ports of a the component as stated in the documentation
     */
    val reset_n = Input(Bool())
    val rdx = Input(UInt (1.W))
    val data = Output(UInt (8.W))
    val valid = Output(Bool())
   })


  // instanciation of modules
  /* 
   * TODO: Instanciate the modules that you need
   */
  val controller = Module(new Controller())
  val counter = Module(new Counter())
  val shiftRegister = Module(new ShiftRegister())

  // connections between modules
  /* 
   * TODO: connect the signals between the modules
   */
  //controller connections
  controller.io.reset_n := io.reset_n
  controller.io.rdx := io.rdx
  controller.io.cnt_set := counter.io.cnt_set
  
  // counter connections
  counter.io.reset_n := io.reset_n
  counter.io.cnt_en := controller.io.cnt_en

  // shift register connections
  shiftRegister.io.rdx := io.rdx 

  // global I/O 
  /* 
   * TODO: Describe output behaviour based on the input values and the internal signals
   */
  io.data := shiftRegister.io.data
  io.valid := controller.io.valid 
}




// class ReadSerial extends Module{
  
//   val io = IO(new Bundle {
//     /* 
//      * TODO: Define IO ports of a the component as stated in the documentation
//      */
//      val reset_n = Input(Bool())
//      val rdx = Input(UInt (1.W))
//      val data = Output(UInt (8.W))
//      val valid = Output(Bool())

//     })

//   // internal variables
//   /* 
//    * TODO: Define internal variables (registers and/or wires), if needed
//    */
  
//   val counter = RegInit(0.U(3.W)) // 3 bits to count from 0 to 7
//   val cnt_en = RegInit(false.B) // counter enable
//   val shift_reg = RegInit(0.U(8.W)) // 8 bits to store the received data
//   val valid_reg = RegInit(false.B)

//   //initializing
//   io.data  := shift_reg      // defaults: always driven
//   io.valid := valid_reg
//   valid_reg := false.B       // valid is high for only one cycle


//   // state machine
//   /* 
//    * TODO: Describe functionality if the controller as a state machine
//    */
  
//   when(io.reset_n === false.B) {
//     counter := 0.U
//     cnt_en := false.B
//     shift_reg := 0.U
//   } .elsewhen (cnt_en === true.B) {
//     shift_reg := Cat(shift_reg(6,0), io.rdx) // shift in the received bit
//     counter := counter + 1.U
//     when (counter === 7.U) {
//       cnt_en := false.B
//       valid_reg := true.B // data is valid after receiving 8 bits
//     } 
//   } .elsewhen (io.rdx === 0.U) { // start bit detected
//     cnt_en := true.B
//     counter := 0.U
//     shift_reg := 0.U
//   }

// }

