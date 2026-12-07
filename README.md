# torontorch

![Java](https://img.shields.io/badge/Java-11+-orange?logo=openjdk)
![CUDA](https://img.shields.io/badge/CUDA-Ampere+-76B900?logo=nvidia)
![Maven](https://img.shields.io/badge/build-Maven-C71A36?logo=apachemaven)
![JCuda](https://img.shields.io/badge/JCuda-12.6-blue)

**torontorch** is a minimal deep learning library for Java, built around a reverse-mode autograd engine.

The library features the following built in components:
- *Tensors* with automatic differentiation, and arbitrary dimension support
- *CPU and CUDA backends* that allow you to manipulate Tensors on either a CPU, or an NVIDIA GPU (Ampere or newer)
- *Neural network building blocks* that allow you to easily define neural networks without worrying about the mathematics behind them. Saving utilities are also included.
- *Data loaders* for CSVs and MNIST, supporting batched delivery
- *GUI tools* to visualize system telemetry and loss curves

# User Stories


| User Story | Person
| :--- | :---: 
| Story # 1 | Person # 1
| Story # 2 | Person # 2
| Story # 3 | Person # 3
| Story # 4 | Person # 4

# External API Information

## JCUDA

## TODO: ADD YOURS

# Demos

# Legacy - Infodump

Our tensor is a multidimensional matrix of floats supporting a variety of mathematical operations with corresponding
gradient
propagation methods.

To support operations being performed on a variety of devices, a tensor object stores its data and calls operations
through Storage and Backend interfaces.

Let's say we want to matrix multiply a nxm matrix by a mxl matrix.

1. We initialize the first tensor by passing an array of floats of length n*m, the desired shape of the matrix, and the
   device operations will be performed on to the tensor constructor.
    1. `StorageFactory` will create storage on the specified device to store the input floats.
2. The second tensor is created in the same way.
3. Use the `TensorOps.matmul` static method on the two matrices.
    1. A Backend for the input tensor's device is created by the `BackendFactory`.
    2. The Backend performs the calculations for matmul and produces a result tensor.
    3. The backwards propagation method of the result tensor is set to propagate its gradients to the input tensors.
    4. Result tensor is returned.
 