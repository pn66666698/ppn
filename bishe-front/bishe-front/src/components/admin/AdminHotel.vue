<template>
  <div class="admin-hotel-manager">
    <el-card>
      <!-- 标题与操作按钮 -->
      <div class="header">
        <h2>酒店管理</h2>
        <el-button type="primary" @click="openAddHotelDialog">
          <el-icon><Plus /></el-icon>新增酒店
        </el-button>
      </div>

      <!-- 搜索区 -->
      <div class="search-bar">
        <el-input
            v-model="searchKey"
            placeholder="搜索酒店名称或地址"
            prefix-icon="Search"
            clearable
            @keyup.enter="loadHotelList"
            style="width: 300px"
        />
        <el-button type="primary" @click="loadHotelList" style="margin-left: 10px">
          <el-icon><Search /></el-icon>搜索
        </el-button>
        <el-button @click="resetSearch" style="margin-left: 10px">重置</el-button>
      </div>

      <!-- 酒店列表 -->
      <el-table
          :data="hotelList"
          border
          stripe
          :loading="listLoading"
          empty-text="暂无酒店数据"
          style="width: 100%; margin-top: 20px"
      >
        <el-table-column type="index" label="序号" width="80" />
        <el-table-column prop="hotelId" label="酒店ID" width="100" />
        <el-table-column label="酒店图片" width="120">
          <template #default="scope">
            <el-image
                :src="getCoverImage(scope.row)"
                alt="酒店图片"
                width="60"
                height="60"
                fit="cover"
                v-if="scope.row.coverImg"
                :error="errorImage"
            />
            <div class="no-img" v-else>无图</div>
          </template>
        </el-table-column>
        <el-table-column prop="hotelName" label="酒店名称" width="200" />
        <el-table-column prop="address" label="地址" width="300" />
        <el-table-column prop="price" label="最低价格" width="120">
          <template #default="scope">¥{{ scope.row.price ? scope.row.price.toFixed(2) : '0.00' }}</template>
        </el-table-column>
        <el-table-column prop="starLevel" label="星级" width="100">
          <template #default="scope">
            <el-rate
                :value="scope.row.starLevel || 0"
                disabled
                allow-half
                max="5"
            />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-switch
                v-model="scope.row.status"
                :active-value="1"
                :inactive-value="0"
                @change="handleStatusChange(scope.row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleViewDetail(scope.row.hotelId)">
              <el-icon><Eye /></el-icon>管理
            </el-button>
            <el-button type="warning" size="small" @click="handleEditHotel(scope.row.hotelId)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDeleteHotel(scope.row.hotelId, scope.row.hotelName)">
              <el-icon><Delete /></el-icon>删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            :page-sizes="[5, 10, 20]"
            :total="total"
            layout="total, sizes, prev, pager, next"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 酒店详情与管理弹窗 -->
    <el-dialog
        v-model="detailVisible"
        title="酒店管理"
        :width="1000"
        :before-close="closeDetailDialog"
    >
      <div v-if="detailLoading" class="loading">加载中...</div>
      <el-tabs v-else v-model="activeTab" type="card">
        <!-- 基本信息标签页 -->
        <el-tab-pane label="基本信息" name="base">
          <el-descriptions column="1" border>
            <el-descriptions-item label="酒店ID">{{ currentHotel.hotelId }}</el-descriptions-item>
            <el-descriptions-item label="酒店名称">{{ currentHotel.hotelName }}</el-descriptions-item>
            <el-descriptions-item label="地址">{{ currentHotel.address }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ currentHotel.phone }}</el-descriptions-item>
            <el-descriptions-item label="星级">
              <el-rate
                  :value="currentHotel.starLevel || 0"
                  disabled
                  allow-half
                  max="5"
              />
            </el-descriptions-item>
            <el-descriptions-item label="最低价格">¥{{ currentHotel.price ? currentHotel.price.toFixed(2) : '0.00' }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="currentHotel.status === 1 ? 'success' : 'danger'">
                {{ currentHotel.status === 1 ? '营业中' : '已停业' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="所属商家">{{ currentHotel.merchantName || '无' }}</el-descriptions-item>
            <el-descriptions-item label="经纬度">
              {{ currentHotel.longitude ? currentHotel.longitude.toFixed(6) : '未知' }}, {{ currentHotel.latitude ? currentHotel.latitude.toFixed(6) : '未知' }}
            </el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ formatDateTime(currentHotel.createTime) }}</el-descriptions-item>
            <el-descriptions-item label="更新时间">{{ formatDateTime(currentHotel.updateTime) }}</el-descriptions-item>
            <el-descriptions-item label="封面图">
              <el-image
                  :src="getCoverImage(currentHotel)"
                  alt="酒店封面"
                  style="max-width: 200px; max-height: 150px"
                  v-if="currentHotel.coverImg"
                  :error="errorImage"
              />
              <div class="no-img" v-else>无封面图</div>
            </el-descriptions-item>
          </el-descriptions>
          <div style="margin-top: 20px; text-align: right;">
            <el-button type="primary" @click="handleEditHotel(currentHotel.hotelId)">
              <el-icon><Edit /></el-icon>编辑基本信息
            </el-button>
          </div>
        </el-tab-pane>

        <!-- 轮播图标签页 -->
        <el-tab-pane label="轮播图片" name="images">
          <div class="carousel-manager">
            <div class="upload-area">
              <el-upload
                  class="upload-demo"
                  action="#"
                  :auto-upload="false"
                  :on-change="handleCarouselUpload"
                  :show-file-list="false"
                  accept="image/*"
              >
                <el-button type="primary">
                  <el-icon><Upload /></el-icon>添加轮播图
                </el-button>
              </el-upload>
              <div class="upload-hint">最多添加10张轮播图，支持JPG、PNG格式，不超过5MB</div>

              <!-- 上传状态显示 -->
              <div v-if="carouselUploading" class="upload-status">
                <el-spinner size="20" />
                <span>上传中...</span>
              </div>
            </div>

            <div v-if="carouselLoading" class="loading">加载中...</div>
            <div v-else class="carousel-list">
              <div
                  v-for="(img, index) in carouselList"
                  :key="img.imageId"
                  class="carousel-item"
              >
                <el-image
                    :src="`/file/${img.imageUrl}`"
                    alt="轮播图"
                    class="carousel-img"
                    fit="cover"
                    :error="errorImage"
                    preview-teleported
                    :preview-src-list="[`/file/${img.imageUrl}`]"
                />
                <div class="carousel-sort">
                  <span>排序: {{ img.sort }}</span>
                </div>
                <div class="carousel-meta">
                  <span class="type-tag">{{ img.imageType === 1 ? '轮播图' : '其他' }}</span>
                  <span class="create-time">{{ formatDateTime(img.createTime) }}</span>
                </div>
                <div class="carousel-actions">
                  <el-button
                      type="text"
                      size="small"
                      class="delete-btn"
                      @click="handleDeleteCarousel(img.imageId, index)"
                  >
                    <el-icon color="#f56c6c"><Delete /></el-icon>删除
                  </el-button>
                </div>
              </div>
              <div class="empty-carousel" v-if="carouselList.length === 0">
                暂无轮播图，点击上方按钮添加
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 房型管理标签页 -->
        <el-tab-pane label="房型管理" name="rooms">
          <div class="room-manager">
            <div class="room-header">
              <el-input
                  v-model="roomSearchKey"
                  placeholder="搜索房型名称"
                  prefix-icon="Search"
                  clearable
                  @keyup.enter="loadRoomList"
                  style="width: 200px"
              />
              <el-button type="primary" @click="loadRoomList" style="margin-left: 10px">搜索</el-button>
              <el-button type="success" @click="openAddRoomDialog" style="margin-left: auto">
                <el-icon><Plus /></el-icon>添加房型
              </el-button>
            </div>

            <el-table
                :data="roomList"
                border
                stripe
                :loading="roomLoading"
                empty-text="暂无房型数据"
                style="width: 100%; margin-top: 10px"
            >
              <el-table-column type="index" label="序号" width="80" />
              <el-table-column prop="roomId" label="房型ID" width="100" />
              <el-table-column label="房型图片" width="120">
                <template #default="scope">
                  <el-image
                      :src="getRoomImage(scope.row)"
                      alt="房型图片"
                      width="60"
                      height="60"
                      fit="cover"
                      :error="errorImage"
                      preview-teleported
                      :preview-src-list="scope.row.img ? [`/file/${scope.row.img}`] : []"
                  />
                  <div class="no-img" v-if="!scope.row.img">无图</div>
                </template>
              </el-table-column>
              <el-table-column prop="roomName" label="房型名称" width="180" />
              <el-table-column prop="price" label="价格" width="120">
                <template #default="scope">¥{{ scope.row.price.toFixed(2) }}</template>
              </el-table-column>
              <el-table-column prop="area" label="面积(㎡)" width="120" />
              <el-table-column prop="bedType" label="床型" width="150" />
              <el-table-column prop="facilities" label="房型设施" width="200" />
              <el-table-column prop="stock" label="库存" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.stock > 0 ? 'success' : 'danger'">
                    {{ scope.row.stock }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="创建时间" width="180">
                <template #default="scope">{{ formatDateTime(scope.row.createTime) }}</template>
              </el-table-column>
              <el-table-column prop="updateTime" label="更新时间" width="180">
                <template #default="scope">{{ formatDateTime(scope.row.updateTime) }}</template>
              </el-table-column>
              <el-table-column label="操作" width="180">
                <template #default="scope">
                  <el-button type="warning" size="small" @click="handleEditRoom(scope.row)">
                    <el-icon><Edit /></el-icon>编辑
                  </el-button>
                  <el-button type="danger" size="small" @click="handleDeleteRoom(scope.row.roomId, scope.row.roomName)">
                    <el-icon><Delete /></el-icon>删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="room-pagination">
              <el-pagination
                  v-model:current-page="roomPageNum"
                  v-model:page-size="roomPageSize"
                  :page-sizes="[5, 10, 20]"
                  :total="roomTotal"
                  layout="total, sizes, prev, pager, next"
                  @size-change="handleRoomSizeChange"
                  @current-change="handleRoomPageChange"
              />
            </div>
          </div>
        </el-tab-pane>

        <!-- 设施管理标签页 -->
        <el-tab-pane label="设施管理" name="facilities">
          <div class="facility-manager">
            <div class="facility-header">
              <el-button type="success" @click="openAddFacilityDialog">
                <el-icon><Plus /></el-icon>添加设施
              </el-button>
            </div>

            <div v-if="facilityLoading" class="loading">加载中...</div>
            <div v-else class="facility-list">
              <el-card
                  v-for="facility in facilityList"
                  :key="facility.facilityId"
                  class="facility-card"
              >
                <!-- 设施图片区域 -->
                <div class="facility-image-container">
                  <el-image
                      :src="getFacilityImage(facility)"
                      alt="设施图片"
                      class="facility-image"
                      fit="cover"
                      :error="errorImage"
                      preview-teleported
                      :preview-src-list="[getFacilityImage(facility)]"
                  />
                </div>

                <!-- 设施内容区域 -->
                <div class="facility-info">
                  <div class="facility-name">{{ facility.facilityName }}</div>
                  <div class="facility-desc">
                    {{ facility.facilityDesc || '暂无设施描述' }}
                  </div>
                  <div class="facility-time">{{ formatDateTime(facility.createTime) }}</div>
                </div>

                <!-- 操作按钮 -->
                <div class="facility-actions">
                  <el-button type="warning" size="small" @click="handleEditFacility(facility)">
                    <el-icon><Edit /></el-icon>编辑
                  </el-button>
                  <el-button type="danger" size="small" @click="handleDeleteFacility(facility.facilityId)">
                    <el-icon><Delete /></el-icon>删除
                  </el-button>
                </div>
              </el-card>
              <div class="empty-facility" v-if="facilityList.length === 0">
                暂无设施，点击上方按钮添加
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>

    <!-- 新增/编辑酒店弹窗 -->
    <el-dialog
        v-model="hotelFormVisible"
        :title="isEditHotel ? '编辑酒店' : '新增酒店'"
        :width="700"
        :before-close="closeHotelFormDialog"
        destroy-on-close
    >
      <el-form
          ref="hotelFormRef"
          :model="hotelFormData"
          :rules="hotelFormRules"
          label-width="120px"
      >
        <el-form-item label="酒店名称" prop="hotelName">
          <el-input v-model="hotelFormData.hotelName" placeholder="请输入酒店名称" />
        </el-form-item>
        <el-form-item label="酒店地址" prop="address">
          <el-input v-model="hotelFormData.address" placeholder="请输入酒店地址" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="hotelFormData.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="酒店星级" prop="starLevel">
          <el-rate
              v-model="hotelFormData.starLevel"
              allow-half
              max="5"
              placeholder="请选择星级"
          />
        </el-form-item>
        <el-form-item label="最低价格" prop="price">
          <el-input
              v-model.number="hotelFormData.price"
              type="number"
              min="0"
              step="0.01"
              placeholder="0.00"
          />
        </el-form-item>

        <!-- 经纬度选择区域（地图选择替换手动输入） -->
        <el-form-item label="位置选择" prop="location">
          <div class="location-buttons">
            <el-button
                type="primary"
                @click="openMapDialog"
                style="margin-right: 10px"
            >
              <el-icon><Map /></el-icon>选择位置
            </el-button>
            <el-button
                type="success"
                @click="getCurrentLocation"
                :loading="gettingLocation"
            >
              <el-icon><Location /></el-icon>当前位置
            </el-button>
          </div>

          <template v-if="hotelFormData.latitude && hotelFormData.longitude">
            <span class="location-info">
              已选：{{ hotelFormData.latitude.toFixed(6) }}, {{ hotelFormData.longitude.toFixed(6) }}
            </span>
          </template>
          <template v-else>
            <span class="location-hint">未选择位置，请点击按钮选择</span>
          </template>

          <!-- 隐藏的经纬度输入框，用于表单绑定 -->
          <el-input
              v-model.number="hotelFormData.latitude"
              type="hidden"
              prop="latitude"
          />
          <el-input
              v-model.number="hotelFormData.longitude"
              type="hidden"
              prop="longitude"
          />
        </el-form-item>

        <el-form-item label="所属商家" prop="merchantId" v-if="isAdmin">
          <el-select v-model="hotelFormData.merchantId" placeholder="请选择商家">
            <el-option
                v-for="merchant in merchantList"
                :key="merchant.merchantId"
                :label="merchant.merchantName"
                :value="merchant.merchantId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="酒店状态" prop="status">
          <el-radio-group v-model="hotelFormData.status">
            <el-radio :label="1">营业中</el-radio>
            <el-radio :label="0">已停业</el-radio>
          </el-radio-group>
        </el-form-item>

        <!-- 酒店封面图上传 -->
        <el-form-item label="封面图" prop="coverImg">
          <el-upload
              class="upload-demo"
              action="#"
              :auto-upload="false"
              :on-change="handleHotelCoverUpload"
              :show-file-list="false"
              accept="image/*"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>选择封面图
            </el-button>
          </el-upload>

          <!-- 上传状态与结果显示 -->
          <div v-if="hotelCoverUploading" class="upload-status">
            <el-spinner size="20" />
            <span>上传中...</span>
          </div>
          <div v-if="hotelCoverFileInfo" class="upload-success">
            <el-icon color="#10b981"><Check /></el-icon>
            <span>已上传：{{ hotelCoverFileInfo.originalName }}</span>
            <el-button
                type="text"
                size="small"
                @click="clearHotelCoverUpload"
                class="clear-btn"
            >
              清除
            </el-button>
          </div>
          <div class="form-hint">支持JPG、PNG格式，建议尺寸1200x800px，不超过5MB</div>

          <!-- 预览区域 -->
          <div v-if="hotelFormData.coverImg" class="image-preview">
            <el-image
                :src="`/file/${hotelFormData.coverImg}`"
                alt="封面预览"
                class="preview-img"
                fit="cover"
                :error="errorImage"
            />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="hotelFormVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHotelForm">{{ isEditHotel ? '更新' : '保存' }}</el-button>
      </template>
    </el-dialog>

    <!-- 新增/编辑房型弹窗 -->
    <el-dialog
        v-model="roomFormVisible"
        :title="isEditRoom ? '编辑房型' : '新增房型'"
        :width="600"
        :before-close="closeRoomFormDialog"
        destroy-on-close
    >
      <el-form
          ref="roomFormRef"
          :model="roomFormData"
          :rules="roomFormRules"
          label-width="120px"
      >
        <el-form-item label="房型名称" prop="roomName">
          <el-input v-model="roomFormData.roomName" placeholder="请输入房型名称" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input
              v-model.number="roomFormData.price"
              type="number"
              min="0"
              step="0.01"
              placeholder="0.00"
          />
        </el-form-item>
        <el-form-item label="面积(㎡)" prop="area">
          <el-input
              v-model.number="roomFormData.area"
              type="number"
              min="5"
              step="0.1"
              placeholder="30"
          />
        </el-form-item>
        <el-form-item label="床型" prop="bedType">
          <el-input v-model="roomFormData.bedType" placeholder="如：1张1.8m大床" />
          <div class="form-hint">建议格式：数量+尺寸+类型（如：2张1.2m单人床）</div>
        </el-form-item>
        <el-form-item label="库存数量" prop="stock">
          <el-input
              v-model.number="roomFormData.stock"
              type="number"
              min="0"
              placeholder="0"
          />
        </el-form-item>
        <el-form-item label="房型设施" prop="facilities">
          <el-input v-model="roomFormData.facilities" type="textarea" rows="3" placeholder="请输入房型设施，多个用逗号分隔" />
          <div class="form-hint">例如：免费WiFi,空调,独立卫生间,24小时热水</div>
        </el-form-item>

        <!-- 房型图片上传 -->
        <el-form-item label="房型图片" prop="img">
          <el-upload
              class="upload-demo"
              action="#"
              :auto-upload="false"
              :on-change="handleRoomImageUpload"
              :show-file-list="false"
              accept="image/*"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>选择房型图片
            </el-button>
          </el-upload>

          <!-- 上传状态与结果显示 -->
          <div v-if="roomImageUploading" class="upload-status">
            <el-spinner size="20" />
            <span>上传中...</span>
          </div>
          <div v-if="roomImageFileInfo" class="upload-success">
            <el-icon color="#10b981"><Check /></el-icon>
            <span>已上传：{{ roomImageFileInfo.fileName }}</span>
            <el-button
                type="text"
                size="small"
                @click="clearRoomImageUpload"
                class="clear-btn"
            >
              清除
            </el-button>
          </div>
          <div class="form-hint">支持JPG、PNG格式，建议尺寸800x600px，不超过5MB</div>

          <!-- 预览区域 -->
          <div v-if="roomFormData.img" class="image-preview">
            <el-image
                :src="`/file/${roomFormData.img}`"
                alt="房型预览"
                class="preview-img"
                fit="cover"
                :error="errorImage"
            />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roomFormVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRoomForm">{{ isEditRoom ? '更新' : '保存' }}</el-button>
      </template>
    </el-dialog>

    <!-- 新增/编辑设施弹窗 -->
    <el-dialog
        v-model="facilityFormVisible"
        :title="isEditFacility ? '编辑设施' : '新增设施'"
        :width="500"
        :before-close="closeFacilityFormDialog"
        destroy-on-close
    >
      <el-form
          ref="facilityFormRef"
          :model="facilityFormData"
          :rules="facilityFormRules"
          label-width="100px"
      >
        <el-form-item label="设施名称" prop="facilityName">
          <el-input v-model="facilityFormData.facilityName" placeholder="请输入设施名称" />
        </el-form-item>
        <el-form-item label="设施描述" prop="facilityDesc">
          <el-input v-model="facilityFormData.facilityDesc" type="textarea" rows="3" placeholder="请输入设施描述" />
        </el-form-item>

        <!-- 设施图片上传 -->
        <el-form-item label="设施图片" prop="facilityImg">
          <el-upload
              class="upload-demo"
              action="#"
              :auto-upload="false"
              :on-change="handleFacilityImageUpload"
              :show-file-list="false"
              accept="image/*"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>选择图片
            </el-button>
          </el-upload>

          <!-- 上传状态与结果显示 -->
          <div v-if="facilityImageUploading" class="upload-status">
            <el-spinner size="20" />
            <span>上传中...</span>
          </div>
          <div v-if="facilityImageFileInfo" class="upload-success">
            <el-icon color="#10b981"><Check /></el-icon>
            <span>已上传：{{ facilityImageFileInfo.originalName }}</span>
            <el-button
                type="text"
                size="small"
                @click="clearFacilityImageUpload"
                class="clear-btn"
            >
              清除
            </el-button>
          </div>
          <div class="form-hint">支持JPG、PNG格式，建议尺寸300x300px，不超过5MB</div>

          <!-- 预览区域 -->
          <div v-if="facilityFormData.facilityImg" class="image-preview">
            <el-image
                :src="`/file/${facilityFormData.facilityImg}`"
                alt="设施预览"
                class="preview-img"
                fit="cover"
                :error="errorImage"
            />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="facilityFormVisible = false">取消</el-button>
        <el-button type="primary" @click="submitFacilityForm">{{ isEditFacility ? '更新' : '保存' }}</el-button>
      </template>
    </el-dialog>

    <!-- 地图选择弹窗 -->
    <el-dialog
        v-model="mapVisible"
        title="选择酒店位置（点击地图确定）"
        :width="800"
        :before-close="closeMapDialog"
    >
      <div v-if="mapLoading" class="map-loading">
        <el-spinner size="30" />
        <span>地图加载中...</span>
      </div>
      <!-- 地图容器 -->
      <div id="mapContainer" class="map-container" v-else />
      <template #footer>
        <el-button @click="closeMapDialog">取消</el-button>
        <el-button type="primary" @click="confirmMapSelection">确认选择</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {ref, reactive, onMounted, nextTick, watch, onUnmounted} from "vue";
import {Plus, Search, Expand as Eye, Edit, Delete, Upload, Check, MapLocation as Map, Location} from "@element-plus/icons-vue";
import {ElMessage, ElMessageBox} from "element-plus";

// 导入API
import {
  getAllHotelService,
  getAllMerchantService,
  addHotelService,
  editHotelService,
  queryHotelByPageService,
  deleteHotelService,
  getHotelFacilityService,
  addHotelFacilityService,
  deleteHotelFacilityService,
  editHotelFacilityService,
  addHotelImageService,
  deleteCarouselService,
  getCarouselService,
  getHotelDetailService,
  addHotelRoomService,
  updateHotelRoomService,
  deleteHotelRoomService,
  queryHotelRoomPageService
} from "@/api/hotel.js";
// 导入文件上传接口
import {fileUploadService} from "@/api/file.js";

// 状态定义
const hotelList = ref([]);
const total = ref(0);
const pageNum = ref(1);
const pageSize = ref(10);
const searchKey = ref("");
const listLoading = ref(false);
const merchantList = ref([]);
const isAdmin = ref(true);

// 详情与管理状态
const detailVisible = ref(false);
const detailLoading = ref(false);
const currentHotel = ref({});
const activeTab = ref("base");

// 轮播图、房型、设施状态
const carouselList = ref([]);
const carouselLoading = ref(false);
const carouselUploading = ref(false); // 轮播图上传状态

const roomList = ref([]);
const roomTotal = ref(0);
const roomPageNum = ref(1);
const roomPageSize = ref(10);
const roomSearchKey = ref("");
const roomLoading = ref(false);

const facilityList = ref([]);
const facilityLoading = ref(false);

// 文件上传相关状态
const hotelCoverUploading = ref(false); // 酒店封面上传中
const hotelCoverFileInfo = ref(null);  // 酒店封面上传结果

const roomImageUploading = ref(false); // 房型图片上传中
const roomImageFileInfo = ref(null);   // 房型图片上传结果

const facilityImageUploading = ref(false); // 设施图片上传中
const facilityImageFileInfo = ref(null);   // 设施图片上传结果

// 表单状态 - 严格匹配后端字段
const hotelFormVisible = ref(false);
const isEditHotel = ref(false);
const hotelFormRef = ref(null);
const hotelFormData = reactive({
  hotelId: null,
  hotelName: "",
  address: "",
  phone: "",
  starLevel: 0,
  price: 0,
  merchantId: null,
  status: 1,
  coverImg: "", // 存储上传后的文件名
  longitude: null,
  latitude: null
});

// 房型表单（匹配后端字段，图片字段为img）
const roomFormVisible = ref(false);
const isEditRoom = ref(false);
const roomFormRef = ref(null);
const roomFormData = reactive({
  roomId: null,
  hotelId: null,
  roomName: "",
  price: 0,
  area: 30,
  bedType: "",
  stock: 0,
  facilities: "",
  img: null  // 匹配后端img字段
});

// 设施表单
const facilityFormVisible = ref(false);
const isEditFacility = ref(false);
const facilityFormRef = ref(null);
const facilityFormData = reactive({
  facilityId: null,
  hotelId: null,
  facilityName: "",
  facilityDesc: "",
  facilityImg: "" // 存储上传后的文件名
});

// 地图相关状态（核心新增功能）
const mapVisible = ref(false);
const mapLoading = ref(false);
const gettingLocation = ref(false); // 获取当前位置的加载状态
let mapInstance = null; // 地图实例
let selectedPoint = null; // 选中的坐标
let isBMapLoaded = false; // 百度地图API是否加载完成
// 位置验证方法
const validateLocation = (rule, value, callback) => {
  if (!hotelFormData.latitude || !hotelFormData.longitude) {
    return callback(new Error("请通过地图选择位置"));
  }
  callback();
};
// 表单验证规则（更新位置验证）
const hotelFormRules = reactive({
  hotelName: [{required: true, message: "请输入酒店名称", trigger: "blur"}],
  address: [{required: true, message: "请输入酒店地址", trigger: "blur"}],
  phone: [{required: true, message: "请输入联系电话", trigger: "blur"}],
  starLevel: [{required: true, message: "请选择酒店星级", trigger: "change"}],
  price: [
    {required: true, message: "请输入最低价格", trigger: "blur"},
    {type: "number", min: 0, message: "价格不能为负数", trigger: "blur"}
  ],
  location: [
    { required: true, validator: validateLocation, trigger: ["blur", "change"] }
  ],
  merchantId: [{required: isAdmin.value, message: "请选择所属商家", trigger: "change"}],
  coverImg: [{required: true, message: "请上传封面图", trigger: "change"}]
});



// 设施表单规则
const facilityFormRules = reactive({
  facilityName: [{required: true, message: "请输入设施名称", trigger: "blur"}],
  facilityImg: [{required: true, message: "请上传设施图片", trigger: "change"}]
});


// 修复打开新增房型弹窗
const openAddRoomDialog = () => {
  isEditRoom.value = false;
  // 使用Object.assign确保响应式更新
  Object.assign(roomFormData, {
    roomId: null,
    hotelId: currentHotel.value.hotelId,
    roomName: "",
    price: 0,
    area: 30,
    bedType: "",
    stock: 0,
    facilities: "",
    img: null
  });

  roomImageUploading.value = false;
  roomImageFileInfo.value = null;
  roomFormVisible.value = true;

  nextTick(() => {
    if (roomFormRef.value) {
      roomFormRef.value.resetFields();
      // 重置后重新设置hotelId
      roomFormData.hotelId = currentHotel.value.hotelId;
    }
  });
};
// 工具方法：获取图片URL
const getCoverImage = (hotel) => {
  if (hotel.coverImg) {
    return `/file/${hotel.coverImg}`;
  }
  return "https://cube.elemecdn.com/e/fd/0fc7d205a967d264ade8d915876jpeg.jpeg"; // 默认占位图
};

const getRoomImage = (room) => {
  if (room.img) {
    return `/file/${room.img}`;
  }
  return "https://cube.elemecdn.com/e/fd/0fc7d205a967d264ade8d915876jpeg.jpeg"; // 默认占位图
};

const getFacilityImage = (facility) => {
  if (facility.facilityImg) {
    return `/file/${facility.facilityImg}`;
  }
  return "https://cube.elemecdn.com/e/fd/0fc7d205a967d264ade8d915876jpeg.jpeg"; // 默认占位图
};

// 图片加载错误处理
const errorImage = (e) => {
  e.target.src = "https://cube.elemecdn.com/e/fd/0fc7d205a967d264ade8d915876jpeg.jpeg";
};

const formatDateTime = (dateStr) => {
  if (!dateStr) return "-";
  const date = new Date(dateStr.replace('T', ' '));
  return date.toLocaleString("zh-CN", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit"
  });
};

// 加载酒店列表
const loadHotelList = async () => {
  listLoading.value = true;
  try {
    const res = await queryHotelByPageService(pageNum.value, pageSize.value, searchKey.value);
    if (res.flag && res.code === 200) {
      hotelList.value = res.data.data || [];
      total.value = res.data.total || 0;
    } else {
      ElMessage.error(res.message || "加载酒店列表失败");
    }
  } catch (err) {
    console.error("加载酒店列表错误:", err);
    ElMessage.error("网络错误，加载失败");
  } finally {
    listLoading.value = false;
  }
};

// 加载商家列表
const loadMerchantList = async () => {
  try {
    const res = await getAllMerchantService();
    if (res.flag && res.code === 200) {
      merchantList.value = res.data || [];
    } else {
      ElMessage.error(res.message || "加载商家列表失败");
    }
  } catch (err) {
    console.error("加载商家列表错误:", err);
  }
};

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size;
  pageNum.value = 1;
  loadHotelList();
};

const handlePageChange = (page) => {
  pageNum.value = page;
  loadHotelList();
};

// 搜索重置
const resetSearch = () => {
  searchKey.value = "";
  pageNum.value = 1;
  loadHotelList();
};

// 查看酒店详情与管理
const handleViewDetail = async (hotelId) => {
  detailVisible.value = true;
  detailLoading.value = true;
  try {
    const res = await getHotelDetailService(hotelId);
    if (res.flag && res.code === 200) {
      currentHotel.value = res.data || {};
      loadCarouselList(hotelId);
      loadRoomList(hotelId);
      loadFacilityList(hotelId);
    } else {
      ElMessage.error(res.message || "获取酒店详情失败");
    }
  } catch (err) {
    console.error("获取酒店详情错误:", err);
    ElMessage.error("网络错误，获取失败");
  } finally {
    detailLoading.value = false;
  }
};

// 关闭详情弹窗
const closeDetailDialog = () => {
  detailVisible.value = false;
  currentHotel.value = {};
  carouselList.value = [];
  roomList.value = [];
  facilityList.value = [];
};

// 加载轮播图列表
const loadCarouselList = async (hotelId) => {
  carouselLoading.value = true;
  try {
    const res = await getCarouselService(hotelId);
    if (res.flag && res.code === 200) {
      carouselList.value = res.data || [];
    } else {
      ElMessage.error(res.message || "获取轮播图失败");
    }
  } catch (err) {
    console.error("获取轮播图错误:", err);
  } finally {
    carouselLoading.value = false;
  }
};

// 轮播图上传方法
const handleCarouselUpload = async (uploadFile) => {
  // 1. 验证文件大小
  if (uploadFile.size > 5 * 1024 * 1024) {
    ElMessage.error("图片大小不能超过5MB");
    return;
  }

  carouselUploading.value = true;
  try {
    // 2. 上传文件到文件服务器
    const uploadRes = await fileUploadService(uploadFile.raw);
    if (!uploadRes.flag || uploadRes.code !== 200) {
      ElMessage.error(uploadRes.message || "文件上传失败");
      return;
    }

    // 3. 验证酒店ID是否存在
    if (!currentHotel.value?.hotelId) {
      ElMessage.error("未获取到酒店信息，请关闭弹窗重新进入");
      return;
    }

    // 4. 调用添加轮播图接口
    const res = await addHotelImageService(
        currentHotel.value.hotelId,
        uploadRes.data.fileName
    );

    if (!res.flag || res.code !== 200) {
      ElMessage.error(res.message || "轮播图添加失败");
      return;
    }

    // 5. 刷新列表
    ElMessage.success("轮播图添加成功");
    loadCarouselList(currentHotel.value.hotelId);

  } catch (err) {
    console.error("上传轮播图错误:", err);
    ElMessage.error("网络错误，上传失败");
  } finally {
    carouselUploading.value = false;
  }
};

// 监听酒店详情加载，确保轮播图列表正确刷新
watch(currentHotel, (newVal) => {
  if (newVal.hotelId && activeTab.value === 'images') {
    loadCarouselList(newVal.hotelId);
  }
}, { deep: true });

// 删除轮播图
const handleDeleteCarousel = async (imageId, index) => {
  try {
    await ElMessageBox.confirm(
        "确定删除这张轮播图吗？",
        "确认删除",
        {
          type: "warning",
          confirmButtonText: "删除",
          cancelButtonText: "取消"
        }
    );
    const res = await deleteCarouselService(imageId);
    if (res.flag && res.code === 200) {
      ElMessage.success("删除成功");
      carouselList.value.splice(index, 1);
    } else {
      ElMessage.error(res.message || "删除失败");
    }
  } catch (err) {
    if (err === "cancel") return;
    console.error("删除轮播图错误:", err);
    ElMessage.error("网络错误，删除失败");
  }
};

// 加载房型列表
const loadRoomList = async (hotelId) => {
  roomLoading.value = true;
  try {
    const res = await queryHotelRoomPageService(
        hotelId || currentHotel.value.hotelId,
        roomPageNum.value,
        roomPageSize.value,
        roomSearchKey.value
    );
    if (res.flag && res.code === 200) {
      roomList.value = res.data.data || [];
      roomTotal.value = res.data.total || 0;
    } else {
      ElMessage.error(res.message || "获取房型列表失败");
    }
  } catch (err) {
    console.error("获取房型列表错误:", err);
    ElMessage.error("网络错误，获取房型列表失败");
  } finally {
    roomLoading.value = false;
  }
};

// 房型分页处理
const handleRoomSizeChange = (size) => {
  roomPageSize.value = size;
  roomPageNum.value = 1;
  loadRoomList();
};

const handleRoomPageChange = (page) => {
  roomPageNum.value = page;
  loadRoomList();
};

// 编辑房型
const handleEditRoom = (row) => {
  isEditRoom.value = true;
  const latestRoom = roomList.value.find(item => item.roomId === row.roomId) || row;

  Object.assign(roomFormData, {
    roomId: latestRoom.roomId,
    hotelId: latestRoom.hotelId,
    roomName: latestRoom.roomName,
    price: latestRoom.price,
    area: latestRoom.area,
    bedType: latestRoom.bedType || "",
    stock: latestRoom.stock,
    facilities: latestRoom.facilities || "",
    img: latestRoom.img || null
  });

  if (latestRoom.img) {
    roomImageFileInfo.value = {
      originalName: `${latestRoom.img.length > 15 ? latestRoom.img.substring(0, 15) + '...' : latestRoom.img}`
    };
  } else {
    roomImageFileInfo.value = null;
  }

  roomFormVisible.value = true;
  nextTick(() => {
    roomFormRef.value?.resetFields();
  });
};

// 修复房型图片上传方法
const handleRoomImageUpload = async (uploadFile) => {
  if (uploadFile.size > 5 * 1024 * 1024) {
    ElMessage.error("图片大小不能超过5MB");
    return;
  }

  roomImageUploading.value = true;
  try {
    const res = await fileUploadService(uploadFile.raw);
    console.log("文件上传接口返回：", res);

    if (res.flag && res.code === 200) {
      const fileKey = res.data.fileName;
      if (!fileKey) {
        ElMessage.error("上传成功，但未获取到图片标识");
        return;
      }

      // 直接赋值，确保数据同步
      roomFormData.img = fileKey;

      roomImageFileInfo.value = {
        originalName: uploadFile.name,
        fileName: fileKey
      };

      console.log("绑定img字段后的数据：", roomFormData);
      ElMessage.success("房型图片上传成功");

      // 手动触发表单验证更新
      nextTick(() => {
        roomFormRef.value?.validateField('img');
      });
    } else {
      ElMessage.error(res.message || "房型图片上传失败");
      clearRoomImageUpload();
    }
  } catch (err) {
    console.error("上传错误详情：", err);
    ElMessage.error("网络错误，上传失败");
    clearRoomImageUpload();
  } finally {
    roomImageUploading.value = false;
  }
};

// 修复提交房型表单方法
const submitRoomForm = async () => {
  try {
    // 先检查图片是否上传
    if (!roomFormData.img) {
      ElMessage.error("请上传房型图片");
      return;
    }

    await roomFormRef.value.validate();

    const submitData = {
      ...roomFormData,
      price: Number(roomFormData.price),
      area: Number(roomFormData.area),
      stock: Number(roomFormData.stock),
      // 确保img字段正确传递
      img: roomFormData.img
    };

    console.log("最终提交数据：", submitData);

    let res;
    if (isEditRoom.value) {
      res = await updateHotelRoomService(submitData);
    } else {
      res = await addHotelRoomService(submitData);
    }

    if (res.flag && res.code === 200) {
      ElMessage.success(isEditRoom.value ? "房型更新成功" : "房型添加成功");
      roomFormVisible.value = false;
      loadRoomList();
    } else {
      ElMessage.error(res.message || (isEditRoom.value ? "更新失败" : "添加失败"));
    }
  } catch (err) {
    if (err.name === "ValidationError") {
      ElMessage.error("请完善表单信息");
      return;
    }
    console.error("提交房型错误:", err);
    ElMessage.error("网络错误，操作失败");
  }
};

// 修复清除房型图片方法
const clearRoomImageUpload = () => {
  roomFormData.img = null;
  roomImageFileInfo.value = null;
  // 清除后重新验证
  nextTick(() => {
    roomFormRef.value?.validateField('img');
  });
};


// 关闭房型表单弹窗
const closeRoomFormDialog = () => {
  roomFormVisible.value = false;
};


// 优化房型表单验证规则
const roomFormRules = reactive({
  roomName: [{required: true, message: "请输入房型名称", trigger: "blur"}],
  price: [
    {required: true, message: "请输入价格", trigger: "blur"},
    {type: "number", min: 0, message: "价格不能为负数", trigger: "blur"}
  ],
  area: [
    {required: true, message: "请输入面积", trigger: "blur"},
    {type: "number", min: 5, message: "面积不能小于5㎡", trigger: "blur"}
  ],
  bedType: [{required: true, message: "请输入床型", trigger: "blur"}],
  stock: [
    {required: true, message: "请输入库存数量", trigger: "blur"},
    {type: "number", min: 0, message: "库存不能为负数", trigger: "blur"}
  ],
  img: [
    {
      required: true,
      validator: (rule, value, callback) => {
        if (!roomFormData.img) {
          callback(new Error("请上传房型图片"));
        } else {
          callback();
        }
      },
      trigger: "change"
    }
  ]
});

// 删除房型
const handleDeleteRoom = async (roomId, roomName) => {
  try {
    await ElMessageBox.confirm(
        `确定删除房型【${roomName}】吗？删除后相关数据将不可恢复`,
        "确认删除",
        {
          type: "danger",
          confirmButtonText: "删除",
          cancelButtonText: "取消",
          confirmButtonClass: "el-button--danger"
        }
    );

    const res = await deleteHotelRoomService(roomId);
    if (res.flag && res.code === 200) {
      ElMessage.success("删除成功");
      loadRoomList();
    } else {
      ElMessage.error(res.message || "删除失败");
    }
  } catch (err) {
    if (err === "cancel") return;
    console.error("删除房型错误:", err);
    ElMessage.error("网络错误，删除失败");
  }
};

// 加载设施列表
const loadFacilityList = async (hotelId) => {
  facilityLoading.value = true;
  try {
    const res = await getHotelFacilityService(hotelId || currentHotel.value.hotelId);
    if (res.flag && res.code === 200) {
      facilityList.value = res.data || [];
    } else {
      ElMessage.error(res.message || "获取设施列表失败");
    }
  } catch (err) {
    console.error("获取设施列表错误:", err);
  } finally {
    facilityLoading.value = false;
  }
};

// 打开新增设施弹窗
const openAddFacilityDialog = () => {
  isEditFacility.value = false;
  Object.assign(facilityFormData, {
    facilityId: null,
    hotelId: currentHotel.value.hotelId,
    facilityName: "",
    facilityDesc: "",
    facilityImg: ""
  });
  facilityImageUploading.value = false;
  facilityImageFileInfo.value = null;
  facilityFormVisible.value = true;
  nextTick(() => {
    facilityFormRef.value?.resetFields();
  });
};

// 编辑设施
const handleEditFacility = (facility) => {
  isEditFacility.value = true;
  const latestFacility = facilityList.value.find(item => item.facilityId === facility.facilityId) || facility;

  Object.assign(facilityFormData, {
    facilityId: latestFacility.facilityId,
    hotelId: latestFacility.hotelId,
    facilityName: latestFacility.facilityName,
    facilityDesc: latestFacility.facilityDesc || "",
    facilityImg: latestFacility.facilityImg || ""
  });

  if (latestFacility.facilityImg) {
    facilityImageFileInfo.value = {
      originalName: `${latestFacility.facilityImg.length > 15 ? latestFacility.facilityImg.substring(0, 15) + '...' : latestFacility.facilityImg}`
    };
  } else {
    facilityImageFileInfo.value = null;
  }

  facilityFormVisible.value = true;
  nextTick(() => {
    facilityFormRef.value?.resetFields();
  });
};

const handleDeleteFacility = async (id) => {
  try {
    await ElMessageBox.confirm(
        `确定删除设施【${name}】吗？此操作不可恢复！`,
        "确认删除",
        {
          type: "danger",
          confirmButtonText: "删除",
          cancelButtonText: "取消"
        }
    );
    const res = await deleteHotelFacilityService(id);
    if (res.flag && res.code === 200) {
      ElMessage.success("删除成功");
      loadFacilityList();
    } else {
      ElMessage.error(res.message || "删除失败");
    }
  } catch (err) {
    if (err === "cancel") return;
    console.error("删除错误:", err);
    ElMessage.error("网络错误，删除失败");
  }
};
// 设施图片上传处理
const handleFacilityImageUpload = async (uploadFile) => {
  if (uploadFile.size > 5 * 1024 * 1024) {
    ElMessage.error("图片大小不能超过5MB");
    return;
  }

  facilityImageUploading.value = true;
  try {
    const res = await fileUploadService(uploadFile.raw);
    if (res.flag && res.code === 200) {
      facilityFormData.facilityImg = res.data.fileName;
      facilityImageFileInfo.value = {
        originalName: uploadFile.name,
        fileName: res.data.fileName
      };
      ElMessage.success("设施图片上传成功");
    } else {
      ElMessage.error(res.message || "设施图片上传失败");
      clearFacilityImageUpload();
    }
  } catch (err) {
    console.error("设施图片上传错误:", err);
    ElMessage.error("网络错误，上传失败");
    clearFacilityImageUpload();
  } finally {
    facilityImageUploading.value = false;
  }
};

// 清除设施图片上传
const clearFacilityImageUpload = () => {
  facilityFormData.facilityImg = "";
  facilityImageFileInfo.value = null;
};

// 关闭设施表单弹窗
const closeFacilityFormDialog = () => {
  facilityFormVisible.value = false;
};

// 提交设施表单
const submitFacilityForm = async () => {
  try {
    await facilityFormRef.value.validate();
    let res;
    if (isEditFacility.value) {
      res = await editHotelFacilityService(facilityFormData);
    } else {
      res = await addHotelFacilityService(facilityFormData);
    }
    if (res.flag && res.code === 200) {
      ElMessage.success(isEditFacility.value ? "设施更新成功" : "设施添加成功");
      facilityFormVisible.value = false;
      loadFacilityList();
    } else {
      ElMessage.error(res.message || (isEditFacility.value ? "更新失败" : "添加失败"));
    }
  } catch (err) {
    if (err.name === "ValidationError") return;
    console.error("提交设施错误:", err);
    ElMessage.error("网络错误，操作失败");
  }
};

// 打开新增酒店弹窗
const openAddHotelDialog = () => {
  isEditHotel.value = false;
  Object.assign(hotelFormData, {
    hotelId: null,
    hotelName: "",
    address: "",
    phone: "",
    starLevel: 0,
    price: 0,
    merchantId: null,
    status: 1,
    coverImg: "",
    longitude: null,
    latitude: null
  });
  hotelCoverUploading.value = false;
  hotelCoverFileInfo.value = null;
  hotelFormVisible.value = true;
  nextTick(() => {
    hotelFormRef.value?.resetFields();
  });
};

// 编辑酒店
const handleEditHotel = async (hotelId) => {
  isEditHotel.value = true;
  try {
    let hotel = hotelList.value.find(item => item.hotelId === hotelId);

    if (!hotel || detailVisible.value) {
      const res = await getHotelDetailService(hotelId);
      if (res.flag && res.code === 200) {
        hotel = res.data || {};
      } else {
        ElMessage.error(res.message || "获取酒店信息失败");
        return;
      }
    }

    Object.assign(hotelFormData, {
      hotelId: hotel.hotelId,
      hotelName: hotel.hotelName,
      address: hotel.address,
      phone: hotel.phone,
      starLevel: hotel.starLevel || 0,
      price: hotel.price || 0,
      merchantId: hotel.merchantId,
      status: hotel.status || 1,
      coverImg: hotel.coverImg || "",
      longitude: hotel.longitude ? Number(hotel.longitude) : null,
      latitude: hotel.latitude ? Number(hotel.latitude) : null
    });

    if (hotel.coverImg) {
      hotelCoverFileInfo.value = {
        originalName: `${hotel.coverImg.length > 15 ? hotel.coverImg.substring(0, 15) + '...' : hotel.coverImg}`
      };
    } else {
      hotelCoverFileInfo.value = null;
    }

    hotelFormVisible.value = true;
    nextTick(() => {
      hotelFormRef.value?.resetFields();
    });
  } catch (err) {
    console.error("编辑酒店错误:", err);
    ElMessage.error("网络错误，获取失败");
  }
};

// 酒店封面上传处理
const handleHotelCoverUpload = async (uploadFile) => {
  if (uploadFile.size > 5 * 1024 * 1024) {
    ElMessage.error("图片大小不能超过5MB");
    return;
  }

  hotelCoverUploading.value = true;
  try {
    const res = await fileUploadService(uploadFile.raw);
    if (res.flag && res.code === 200) {
      hotelFormData.coverImg = res.data.fileName;
      hotelCoverFileInfo.value = {
        originalName: uploadFile.name,
        fileName: res.data.fileName
      };
      ElMessage.success("封面图上传成功");
    } else {
      ElMessage.error(res.message || "封面图上传失败");
      clearHotelCoverUpload();
    }
  } catch (err) {
    console.error("封面图上传错误:", err);
    ElMessage.error("网络错误，上传失败");
    clearHotelCoverUpload();
  } finally {
    hotelCoverUploading.value = false;
  }
};

// 清除酒店封面上传
const clearHotelCoverUpload = () => {
  hotelFormData.coverImg = "";
  hotelCoverFileInfo.value = null;
};

// 关闭酒店表单弹窗
const closeHotelFormDialog = () => {
  hotelFormVisible.value = false;
};

// 提交酒店表单
const submitHotelForm = async () => {
  try {
    await hotelFormRef.value.validate();
    let res;

    // 格式化经纬度，保留6位小数
    const submitData = {
      ...hotelFormData,
      longitude: hotelFormData.longitude ? Number(hotelFormData.longitude.toFixed(6)) : null,
      latitude: hotelFormData.latitude ? Number(hotelFormData.latitude.toFixed(6)) : null
    };

    if (isEditHotel.value) {
      res = await editHotelService(submitData);
    } else {
      res = await addHotelService(submitData);
    }
    if (res.flag && res.code === 200) {
      ElMessage.success(isEditHotel.value ? "酒店更新成功" : "酒店添加成功");
      hotelFormVisible.value = false;
      loadHotelList();
      if (detailVisible.value && currentHotel.value.hotelId === hotelFormData.hotelId) {
        currentHotel.value = {...currentHotel.value, ...submitData};
      }
    } else {
      ElMessage.error(res.message || (isEditHotel.value ? "更新失败" : "添加失败"));
    }
  } catch (err) {
    if (err.name === "ValidationError") return;
    console.error("提交酒店错误:", err);
    ElMessage.error("网络错误，操作失败");
  }
};

// 状态变更
const handleStatusChange = async (row) => {
  const originalStatus = row.status;
  try {
    const updateData = {
      hotelId: row.hotelId,
      status: row.status,
      hotelName: row.hotelName,
      address: row.address,
      phone: row.phone,
      price: row.price,
      starLevel: row.starLevel,
      coverImg: row.coverImg
    };

    const res = await editHotelService(updateData);
    if (!res.flag || res.code !== 200) {
      row.status = originalStatus;
      ElMessage.error(res.message || "状态修改失败");
    } else {
      ElMessage.success(`已${row.status === 1 ? "启用" : "停用"}`);
      if (currentHotel.value.hotelId === row.hotelId) {
        currentHotel.value.status = row.status;
      }
    }
  } catch (err) {
    row.status = originalStatus;
    console.error("状态修改错误:", err);
    ElMessage.error("网络错误，修改失败");
  }
};

// 删除酒店
const handleDeleteHotel = async (hotelId, hotelName) => {
  try {
    await ElMessageBox.confirm(
        `确定删除酒店【${hotelName}】吗？此操作会同时删除相关的房型、图片和设施！`,
        "确认删除",
        {
          type: "danger",
          confirmButtonText: "删除",
          cancelButtonText: "取消"
        }
    );
    const res = await deleteHotelService(hotelId);
    if (res.flag && res.code === 200) {
      ElMessage.success("删除成功");
      loadHotelList();
      if (currentHotel.value.hotelId === hotelId) {
        closeDetailDialog();
      }
    } else {
      ElMessage.error(res.message || "删除失败");
    }
  } catch (err) {
    if (err === "cancel") return;
    console.error("删除酒店错误:", err);
    ElMessage.error("网络错误，删除失败");
  }
};

// 地图相关功能（核心新增）
const openMapDialog = () => {
  mapVisible.value = true;
  nextTick(() => {
    initMap();
  });
};

const closeMapDialog = () => {
  mapVisible.value = false;
  mapInstance = null;
  selectedPoint = null;
};

// 获取当前位置
const getCurrentLocation = () => {
  if (!navigator.geolocation) {
    ElMessage.error("您的浏览器不支持地理位置定位");
    return;
  }

  gettingLocation.value = true;
  navigator.geolocation.getCurrentPosition(
      (position) => {
        gettingLocation.value = false;
        const {latitude, longitude} = position.coords;

        // 百度地图使用的是BD09坐标，这里需要将WGS84坐标转换为BD09
        // 实际项目中建议使用百度地图的坐标转换API
        hotelFormData.latitude = latitude;
        hotelFormData.longitude = longitude;

        ElMessage.success("已获取当前位置");
        // 自动打开地图弹窗并定位
        openMapDialog();
      },
      (error) => {
        gettingLocation.value = false;
        console.error("定位失败:", error);
        switch (error.code) {
          case 1:
            ElMessage.error("请允许获取地理位置权限");
            break;
          case 2:
            ElMessage.error("无法获取位置信息，请稍后重试");
            break;
          case 3:
            ElMessage.error("定位超时，请重试");
            break;
          default:
            ElMessage.error("定位失败，请手动选择位置");
        }
      },
      {timeout: 10000, maximumAge: 0}
  );
};

// 初始化地图
const initMap = () => {
  if (mapInstance) return;
  mapLoading.value = true;

  if (isBMapLoaded) {
    createMapInstance();
    return;
  }

  // 清除旧脚本，避免冲突
  const oldScripts = document.querySelectorAll('script[src*="api.map.baidu.com/getscript"]');
  oldScripts.forEach(script => script.remove());

  // 替换为你的百度地图AK（必须是浏览器端类型）
  const ak = "6wQuZ0VDa6IrijfBgWaY7JwFJhK4QWWX"; // ！！！请替换为你自己的AK
  const script = document.createElement("script");
  script.src = `https://api.map.baidu.com/getscript?v=2.0&ak=${ak}&t=${new Date().getTime()}`;

  script.onload = () => {
    console.log("百度地图API加载成功");
    isBMapLoaded = true;
    createMapInstance();
  };

  script.onerror = () => {
    mapLoading.value = false;
    ElMessage.error("地图加载失败！请检查AK是否有效或白名单设置");
  };

  document.body.appendChild(script);
};

// 创建地图实例
const createMapInstance = () => {
  if (typeof BMap === "undefined") {
    mapLoading.value = false;
    ElMessage.error("地图API初始化失败，请检查AK");
    return;
  }

  const container = document.getElementById("mapContainer");
  if (!container) {
    mapLoading.value = false;
    ElMessage.error("地图容器不存在");
    return;
  }

  // 创建地图实例
  mapInstance = new BMap.Map(container);
  // 设置中心点（编辑时回显或默认北京）
  const defaultPoint = hotelFormData.latitude && hotelFormData.longitude
      ? new BMap.Point(hotelFormData.longitude, hotelFormData.latitude)
      : new BMap.Point(116.404, 39.915);

  mapInstance.centerAndZoom(defaultPoint, 15);
  mapInstance.enableScrollWheelZoom(true);

  // 添加地图控件
  mapInstance.addControl(new BMap.NavigationControl());
  mapInstance.addControl(new BMap.GeolocationControl());

  // 编辑时添加已有位置标记
  if (hotelFormData.latitude && hotelFormData.longitude) {
    const marker = new BMap.Marker(defaultPoint);
    mapInstance.addOverlay(marker);
    selectedPoint = defaultPoint;
  }

  // 地图点击事件（选择位置）
  mapInstance.addEventListener("click", (e) => {
    mapInstance.clearOverlays();
    const marker = new BMap.Marker(e.point);
    mapInstance.addOverlay(marker);
    selectedPoint = e.point;

    // 添加信息窗口显示坐标
    const infoWindow = new BMap.InfoWindow(`经度: ${e.point.lng.toFixed(6)}, 纬度: ${e.point.lat.toFixed(6)}`);
    marker.openInfoWindow(infoWindow);
  });

  mapLoading.value = false;
  ElMessage.success("地图加载完成，点击地图选择位置");
};

// 确认地图选择
const confirmMapSelection = () => {
  if (!selectedPoint) {
    ElMessage.warning("请在地图上点击选择位置");
    return;
  }
  hotelFormData.latitude = selectedPoint.lat;
  hotelFormData.longitude = selectedPoint.lng;
  ElMessage.success("位置选择成功");
  mapVisible.value = false;
};

// 监听标签页切换
watch(activeTab, (newVal) => {
  if (newVal === "rooms" && currentHotel.value.hotelId) {
    loadRoomList();
  } else if (newVal === "facilities" && currentHotel.value.hotelId) {
    loadFacilityList();
  } else if (newVal === "images" && currentHotel.value.hotelId) {
    loadCarouselList(currentHotel.value.hotelId);
  }
});

// 组件卸载时清理
onUnmounted(() => {
  const scripts = document.querySelectorAll('script[src*="api.map.baidu.com"]');
  scripts.forEach(script => script.remove());
  isBMapLoaded = false;
  window.BMap = undefined;
});

// 初始化加载
onMounted(() => {
  loadHotelList();
  if (isAdmin.value) {
    loadMerchantList();
  }
});
</script>

<style scoped>
.admin-hotel-manager {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.search-bar {
  margin-bottom: 10px;
  display: flex;
  align-items: center;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.no-img {
  width: 60px;
  height: 60px;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 12px;
}

.loading {
  text-align: center;
  padding: 20px;
  color: #666;
}

/* 轮播图管理样式 */
.carousel-manager {
  padding: 10px;
}

.upload-area {
  margin-bottom: 20px;
}

.upload-hint {
  margin-top: 5px;
  font-size: 12px;
  color: #999;
}

.carousel-list {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.carousel-item {
  width: 180px;
  height: 140px;
  position: relative;
  border: 1px solid #eee;
  border-radius: 4px;
  overflow: hidden;
}

.carousel-img {
  width: 100%;
  height: 100%;
}

.carousel-sort {
  position: absolute;
  top: 5px;
  left: 5px;
  background: rgba(0, 0, 0, 0.5);
  color: white;
  font-size: 12px;
  padding: 2px 5px;
  border-radius: 3px;
}

.carousel-meta {
  position: absolute;
  bottom: 25px;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.5);
  padding: 3px 5px;
  color: white;
  font-size: 11px;
  display: flex;
  justify-content: space-between;
}

.type-tag {
  background: #409eff;
  padding: 0 3px;
  border-radius: 2px;
}

.create-time {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 100px;
}

.carousel-actions {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.5);
  padding: 5px;
  text-align: right;
}

.empty-carousel {
  text-align: center;
  padding: 40px 0;
  color: #999;
  border: 1px dashed #ddd;
  border-radius: 4px;
  width: 100%;
}

/* 房型管理样式 */
.room-manager {
  padding: 10px;
}

.room-header {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.room-pagination {
  margin-top: 15px;
  text-align: right;
}

/* 设施管理样式 */
.facility-manager {
  padding: 10px;
}

.facility-header {
  margin-bottom: 15px;
  text-align: right;
}

.facility-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 15px;
}

.facility-card {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 15px;
}

.facility-image-container {
  width: 80px;
  height: 80px;
  flex-shrink: 0;
  border-radius: 4px;
  overflow: hidden;
  background-color: #f5f5f5;
  margin-right: 10px;
}

.facility-image {
  width: 100%;
  height: 100%;
}

.facility-info {
  flex: 1;
}

.facility-name {
  font-weight: 600;
  margin-bottom: 5px;
}

.facility-desc {
  color: #666;
  font-size: 13px;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.facility-time {
  font-size: 12px;
  color: #999;
}

.facility-actions {
  display: flex;
  gap: 5px;
}

.empty-facility {
  text-align: center;
  padding: 40px 0;
  color: #999;
  border: 1px dashed #ddd;
  border-radius: 4px;
}

/* 文件上传相关样式 */
.form-hint {
  margin-top: 5px;
  font-size: 12px;
  color: #999;
}

.upload-status {
  margin-top: 8px;
  display: flex;
  align-items: center;
  color: #666;
  font-size: 13px;
}

.upload-status span {
  margin-left: 5px;
}

.upload-success {
  margin-top: 8px;
  display: flex;
  align-items: center;
  color: #10b981;
  font-size: 13px;
}

.upload-success span {
  margin-left: 5px;
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.clear-btn {
  color: #f56c6c !important;
  padding: 0 !important;
  margin-left: 10px;
}

.image-preview {
  margin-top: 10px;
  border-radius: 4px;
  overflow: hidden;
  width: 100%;
  max-width: 300px;
  border: 1px solid #eee;
}

.preview-img {
  width: 100%;
  height: auto;
  max-height: 200px;
}

/* 地图相关样式 */
.location-buttons {
  display: flex;
  margin-bottom: 10px;
}

.location-info {
  color: #0284c7;
  font-size: 14px;
}

.location-hint {
  color: #999;
  font-size: 14px;
}

.map-container {
  width: 100%;
  height: 400px;
  border: 1px solid #eee;
}

.map-loading {
  text-align: center;
  padding: 100px 0;
  color: #666;
  display: flex;
  align-items: center;
  justify-content: center;
}

.map-loading span {
  margin-left: 10px;
  font-size: 14px;
}

/* 深度样式穿透 */
:deep(.el-dialog__body) {
  max-height: 600px;
  overflow-y: auto;
  padding: 20px;
}

:deep(.el-tabs__content) {
  margin-top: 15px;
}

:deep(.el-rate) {
  margin-top: 5px;
}

:deep(.el-upload) {
  margin-bottom: 8px;
}
</style>