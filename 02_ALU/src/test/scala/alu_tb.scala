// ADS I Class Project
// Pipelined RISC-V Core with Hazard Detection and Resolution
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 10/31/2025 by Tobias Jauch (tobias.jauch@rptu.de)

import chisel3._
import chiseltest._
import org.scalatest.flatspec.AnyFlatSpec

import Assignment02._


object ALUTestHelper {
    def testALU(dut: ALU, op: ALUOp.Type, operandA: UInt, operandB: UInt, expectedResult: UInt): Unit = {
      dut.io.operandA.poke(operandA)
      dut.io.operandB.poke(operandB)
      dut.io.operation.poke(op)
      dut.clock.step(1)
      dut.io.aluResult.expect(expectedResult)
    }

    def CLKstep(dut: ALU, n: Int): Unit = dut.clock.step(n)   
}
import ALUTestHelper._   //._ mean import everything from the object


// Test ADD operation
class ALUAddTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_Add_Tester" should "test ADD operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      dut.io.operandA.poke(10.U)
      dut.io.operandB.poke(10.U)
      dut.io.operation.poke(ALUOp.ADD)
      dut.io.aluResult.expect(20.U)
      dut.clock.step(1)

      //ToDo: add more test cases for ADD operation
      // def testALU(op: ALUOp.Type, a: BigInt, b: BigInt, expected: BigInt): Unit = {
      //   dut.io.operandA.poke(a.U)
      //   dut.io.operandB.poke(b.U)
      //   dut.io.operation.poke(op)
      //   dut.clock.step(1)
      //   dut.io.aluResult.expect(expected.U)
      // }

      testALU(dut, ALUOp.ADD, 0.U, 0.U, 0.U)
      CLKstep(dut, 2)
      testALU(dut, ALUOp.ADD, 5.U, 7.U, 12.U)      
      CLKstep(dut, 2)
      testALU(dut, ALUOp.ADD, 15.U, 20.U, 35.U)
      CLKstep(dut, 2)
      testALU(dut, ALUOp.ADD, "hFFFFFFFF".U , "hFFFFFFFF".U, "hFFFFFFFE".U ) // 1FFFFFFFE: 33bits
      CLKstep(dut, 2)
      testALU(dut, ALUOp.ADD, "hFFFFFFFF".U, 1.U, 0.U)                     // overflow to 0

    }
  }
}

// ---------------------------------------------------
// ToDo: Add test classes for all other ALU operations
//---------------------------------------------------
class ALUSubTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_Sub_Tester" should "test SUB operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)  // set timeout to 0 to avoid test timeout, by deafault its 1000 cycles. 

      testALU(dut, ALUOp.SUB, 10.U, 5.U, 5.U)
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SUB, 5.U, 10.U, "hFFFFFFFB".U) // underflow to negative
      CLKstep(dut, 2)
      // underflow wraps around: 0 − 1 = 0xFFFFFFFF (−1)
      testALU(dut, ALUOp.SUB, 0.U, 1.U, "hFFFFFFFF".U)
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SUB, 5.U, 5.U, 0.U) // equal operands
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SUB, 0.U, 0.U, 0.U)
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SUB, "hFFFFFFFF".U , "hFFFFFFFF".U, 0.U )
      CLKstep(dut, 2)
    }
  }
}


class ALUAndTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_AND_Tester" should "test AND operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      testALU(dut, ALUOp.AND, "hF0F0F0F0".U, "hFF00FF00".U, "hF000F000".U) // mixed pattern
      CLKstep(dut, 2)
      testALU(dut, ALUOp.AND, "h12345678".U, 0.U, 0.U)  // AND 0 → 0
      CLKstep(dut, 2)
      testALU(dut, ALUOp.AND, "h12345678".U, "hFFFFFFFF".U, "h12345678".U) // AND all-ones → unchanged
      CLKstep(dut, 2)
      testALU(dut, ALUOp.AND, "hAAAAAAAA".U, "h55555555".U, 0.U) // no common bits → 0
      CLKstep(dut, 2)
      testALU(dut, ALUOp.AND, "h80000001".U, "h80000001".U, "h80000001".U) // A AND A = A, edge bits 31/0
    }
  }
}

class ALUOrTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_OR_Tester" should "test OR operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      testALU(dut, ALUOp.OR, "hF0F0F0F0".U, "hFF00FF00".U, "hFFF0FFF0".U) // mixed pattern
      CLKstep(dut, 2)
      testALU(dut, ALUOp.OR, "h12345678".U, 0.U, "h12345678".U)  // OR 0 → unchanged
      CLKstep(dut, 2)
      testALU(dut, ALUOp.OR, "h12345678".U, "hFFFFFFFF".U, "hFFFFFFFF".U) // OR all-ones → all-ones
      CLKstep(dut, 2)
      testALU(dut, ALUOp.OR, "hAAAAAAAA".U, "h55555555".U, "hFFFFFFFF".U) // no common bits → all-ones
      CLKstep(dut, 2)
      testALU(dut, ALUOp.OR, "h80000001".U, "h80000001".U, "h80000001".U) // A OR A = A, edge bits 31/0
    }
  }
} 

class ALUXorTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_XOR_Tester" should "test XOR operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      testALU(dut, ALUOp.XOR, "hF0F0F0F0".U, "hFF00FF00".U, "h0FF00FF0".U) // mixed pattern
      CLKstep(dut, 2)
      testALU(dut, ALUOp.XOR, "h12345678".U, 0.U, "h12345678".U)  // XOR 0 → unchanged
      CLKstep(dut, 2)
      testALU(dut, ALUOp.XOR, "h12345678".U, "hFFFFFFFF".U, "hEDCBA987".U) // XOR all-ones → bitwise NOT
      CLKstep(dut, 2)
      testALU(dut, ALUOp.XOR, "hAAAAAAAA".U, "h55555555".U, "hFFFFFFFF".U) // no common bits → all-ones
      CLKstep(dut, 2)
      testALU(dut, ALUOp.XOR, "h80000001".U, "h80000001".U, 0.U) // A XOR A = 0
    }
  }
}

// Test SLL operation
class ALUSllTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_Sll_Tester" should "test SLL operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      testALU(dut, ALUOp.SLL, 1.U, 0.U, 1.U)                      // shift by 0 → unchanged
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SLL, 1.U, 31.U, "h80000000".U)           // max shift
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SLL, "hFFFFFFFF".U, 4.U, "hFFFFFFF0".U)  // zeros fill from right
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SLL, "h80000000".U, 1.U, 0.U)            // top bit falls off
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SLL, 1.U, 33.U, 2.U)                     // 33 → low 5 bits = 0001
    }
  }
}

// Test SRL operation
class ALUSrlTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_Srl_Tester" should "test SRL operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      testALU(dut, ALUOp.SRL, "h12345678".U, 0.U, "h12345678".U)  // shift by 0 → unchanged
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SRL, "h80000000".U, 31.U, 1.U)           // max shift
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SRL, "hFFFFFFFF".U, 4.U, "h0FFFFFFF".U)  // zeros fill, not sign
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SRL, 1.U, 1.U, 0.U)                      // bottom bit falls off
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SRL, "h80000000".U, 36.U, "h08000000".U) // 36 → low 5 bits = 4
    }
  }
}

// Test SRA operation
class ALUSraTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_Sra_Tester" should "test SRA operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      testALU(dut, ALUOp.SRA, "hF0000000".U, 0.U, "hF0000000".U)  // shift by 0 → unchanged
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SRA, "h80000000".U, 31.U, "hFFFFFFFF".U) // max shift, negative → all ones
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SRA, "hFFFFFFF0".U, 2.U, "hFFFFFFFC".U)  // −16 >> 2 = −4
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SRA, "h7FFFFFFF".U, 4.U, "h07FFFFFF".U)  // positive → zeros fill
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SRA, "h80000000".U, 33.U, "hC0000000".U) // 33 → low 5 bits = 1
    }
  }
}

// Test SLT operation
class ALUSltTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_Slt_Tester" should "test SLT operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      testALU(dut, ALUOp.SLT, 3.U, 5.U, 1.U)                      // 3 < 5
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SLT, 5.U, 5.U, 0.U)                      // equal → 0
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SLT, "hFFFFFFFF".U, 1.U, 1.U)            // −1 < 1 (signed)
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SLT, 1.U, "hFFFFFFFF".U, 0.U)            // 1 < −1? no
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SLT, "h80000000".U, "h7FFFFFFF".U, 1.U)  // most neg < most pos
    }
  }
}

// Test SLTU operation
class ALUSltuTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_Sltu_Tester" should "test SLTU operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      testALU(dut, ALUOp.SLTU, 3.U, 5.U, 1.U)                     // 3 < 5
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SLTU, 5.U, 5.U, 0.U)                     // equal → 0
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SLTU, "hFFFFFFFF".U, 1.U, 0.U)           // max not < 1 (≠ SLT)
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SLTU, 1.U, "hFFFFFFFF".U, 1.U)           // 1 < max
      CLKstep(dut, 2)
      testALU(dut, ALUOp.SLTU, "h7FFFFFFF".U, "h80000000".U, 1.U) // unsigned compare (≠ SLT)
    }
  }
}

// Test PASSB operation
class ALUPassBTest extends AnyFlatSpec with ChiselScalatestTester {
  "ALU_PassB_Tester" should "test PASSB operation" in {
    test(new ALU).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>
      dut.clock.setTimeout(0)

      testALU(dut, ALUOp.PASSB, 123.U, 456.U, 456.U)                         // normal
      CLKstep(dut, 2)
      testALU(dut, ALUOp.PASSB, "hFFFFFFFF".U, 0.U, 0.U)                     // A ignored, B = 0
      CLKstep(dut, 2)
      testALU(dut, ALUOp.PASSB, 0.U, "hFFFFFFFF".U, "hFFFFFFFF".U)           // B all ones
      CLKstep(dut, 2)
      testALU(dut, ALUOp.PASSB, "h12345678".U, "h80000001".U, "h80000001".U) // edge bits kept
      CLKstep(dut, 2)
      testALU(dut, ALUOp.PASSB, "hAAAAAAAA".U, "h55555555".U, "h55555555".U) // A ≠ B, still B
    }
  }
}