// ADS I Class Project
// Chisel Introduction
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 18/10/2022 by Tobias Jauch (@tojauch)

package readserial

import chisel3._
import chiseltest._
import org.scalatest.flatspec.AnyFlatSpec


/** 
  *read serial tester
  */
class ReadSerialTester extends AnyFlatSpec with ChiselScalatestTester {

  "ReadSerial" should "work" in {
    test(new ReadSerial).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>

        /*dut.io.rxd.poke(...)
         *dut.clock.step(...)
         *dut.io.valid.expect(...)
         *dut.io.data.expect("b11111111".U) 
         *...
         *TODO: Add your testcases here
         */
        dut.io.reset_n.poke(true.B)   // not in reset (your reset is active-low)
        
        dut.io.rdx.poke(1.U)
        dut.clock.step(3)
        //test the valid 
        dut.io.valid.expect(false.B)  

        val bits = Seq(1, 1, 0, 1, 0, 1, 0, 0, 1, 0, 1) // 12 bits: start bit (0), 8 data bits (10100101)
        for (bit <- bits) {
            dut.io.rdx.poke(bit.U)  // poke the bit into rxd
            dut.clock.step()       // step the clock

        }
        
        dut.io.valid.expect(true.B)
        dut.io.data.expect("b10100101".U)

          // one cycle later valid must drop again
        dut.io.rdx.poke(1.U)
        dut.clock.step()
        dut.io.valid.expect(false.B)


        def sendByte(dut: ReadSerial, bits: Seq[Int]): Unit = {
            dut.io.rdx.poke(0.U); dut.clock.step()        // start bit
            for (b <- bits) { dut.io.rdx.poke(b.U); dut.clock.step() }
        }

        def idle(dut: ReadSerial, n: Int): Unit = {
          dut.io.rdx.poke(1.U)
          for (_ <- 0 until n) { dut.clock.step(); dut.io.valid.expect(false.B) }
        }



        dut.io.reset_n.poke(true.B)

        // 1. long idle: valid must never fire
        idle(dut, 20)

        // 2. basic byte
        sendByte(dut, Seq(1,0,1,0,0,1,0,1))
        dut.io.valid.expect(true.B)
        dut.io.data.expect("b10100101".U)
        idle(dut, 1)                       // valid only 1 cycle

        // 3. all zeros (data bits look like start bits)
        sendByte(dut, Seq(0,0,0,0,0,0,0,0))
        dut.io.valid.expect(true.B)
        dut.io.data.expect(0.U)
        idle(dut, 2)

        // 4. all ones (data bits look like idle)
        sendByte(dut, Seq(1,1,1,1,1,1,1,1))
        dut.io.valid.expect(true.B)
        dut.io.data.expect("b11111111".U)
        idle(dut, 2)

        // 5. back-to-back: next start bit right after 8th bit
        sendByte(dut, Seq(0,0,1,1,1,1,0,0))
        dut.io.valid.expect(true.B)
        dut.io.data.expect("b00111100".U)
        sendByte(dut, Seq(1,1,0,0,0,0,1,1))  // no idle in between
        dut.io.valid.expect(true.B)
        dut.io.data.expect("b11000011".U)
        idle(dut, 2)

        // 6. reset in the middle of a transfer
        dut.io.rdx.poke(0.U); dut.clock.step()            // start bit
        for (b <- Seq(1,0,1)) { dut.io.rdx.poke(b.U); dut.clock.step() }
        dut.io.reset_n.poke(false.B); dut.clock.step()    // reset (active low)
        dut.io.reset_n.poke(true.B)
        idle(dut, 10)                                     // old transfer must not finish
        sendByte(dut, Seq(0,1,0,1,1,0,1,0))
        dut.io.valid.expect(true.B)
        dut.io.data.expect("b01011010".U)
        idle(dut, 2)

    }
  }
}

